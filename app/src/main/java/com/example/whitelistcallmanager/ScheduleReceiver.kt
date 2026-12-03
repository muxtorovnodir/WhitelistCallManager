package com.example.whitelistcallmanager

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            scheduleNext(context)
            return
        }
        if (PhoneRules.isScheduleEnabled(context)) {
            val now = Calendar.getInstance()
            val start = PhoneRules.getScheduleStart(context)
            val end = PhoneRules.getScheduleEnd(context)
            val current = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val startMin = start.first * 60 + start.second
            val endMin = end.first * 60 + end.second
            val active = if (startMin == endMin) true else if (startMin < endMin) current >= startMin && current < endMin else current >= startMin || current < endMin
            PhoneRules.setEnabled(context, active)
            scheduleNext(context)
        }
    }

    companion object {
        const val ACTION_UPDATE = "com.example.whitelistcallmanager.UPDATE_SCHEDULE"
        fun scheduleNext(context: Context) {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ScheduleReceiver::class.java).setAction(ACTION_UPDATE)
            val pending = PendingIntent.getBroadcast(context, 7301, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.cancel(pending)
            if (!PhoneRules.isScheduleEnabled(context)) return
            val now = Calendar.getInstance()
            val start = PhoneRules.getScheduleStart(context)
            val end = PhoneRules.getScheduleEnd(context)
            val startMin = start.first * 60 + start.second
            val endMin = end.first * 60 + end.second
            val currentMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val candidates = listOf(startMin, endMin).map { minute ->
                Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, minute / 60)
                    set(Calendar.MINUTE, minute % 60)
                    set(Calendar.SECOND, 5)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val next = candidates.minByOrNull { it.timeInMillis } ?: return
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pending)
        }
    }
}
