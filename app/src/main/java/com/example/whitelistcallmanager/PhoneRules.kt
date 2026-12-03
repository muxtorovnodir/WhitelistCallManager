package com.example.whitelistcallmanager

import android.content.Context

internal object PhoneRules {
    private const val PREFS = "call_guard_settings"
    private const val KEY_NUMBERS = "allowed_numbers"
    private const val KEY_ENABLED = "filter_enabled"
    private const val KEY_SCHEDULE = "schedule_enabled"
    private const val KEY_START = "schedule_start"
    private const val KEY_END = "schedule_end"

    // Uzbekistan numbers: +998901234567, 998901234567 and 901234567
    // are normalized to the same 12-digit value.
    fun normalize(raw: String): String {
        var digits = raw.filter(Char::isDigit)
        if (digits.startsWith("00")) digits = digits.drop(2)
        if (digits.length == 9) digits = "998$digits"
        if (digits.length == 10 && digits.startsWith("8")) digits = "998" + digits.drop(1)
        return digits
    }

    fun getNumbers(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_NUMBERS, emptySet())?.toSet() ?: emptySet()

    fun addNumber(context: Context, raw: String, displayName: String? = null): Boolean {
        val number = normalize(raw)
        if (number.length !in 9..15) return false
        val updated = getNumbers(context).toMutableSet()
        updated.add(number)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putStringSet(KEY_NUMBERS, updated).apply()
        if (!displayName.isNullOrBlank()) prefs.edit().putString("contact_name_$number", displayName).apply()
        return true
    }

    fun removeNumber(context: Context, number: String) {
        val updated = getNumbers(context).toMutableSet()
        updated.remove(number)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_NUMBERS, updated).remove("contact_name_$number").apply()
    }

    fun getDisplayName(context: Context, number: String): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("contact_name_$number", null)

    fun removeNumbers(context: Context, numbers: Set<String>) {
        val updated = getNumbers(context).toMutableSet()
        updated.removeAll(numbers)
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY_NUMBERS, updated)
        numbers.forEach { editor.remove("contact_name_$it") }
        editor.apply()
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun isScheduleEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SCHEDULE, false)

    fun setScheduleEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SCHEDULE, enabled).apply()
        ScheduleReceiver.scheduleNext(context)
    }

    fun getScheduleStart(context: Context): Pair<Int, Int> = getTime(context, KEY_START, 22 * 60)
    fun getScheduleEnd(context: Context): Pair<Int, Int> = getTime(context, KEY_END, 7 * 60)

    fun setScheduleStart(context: Context, hour: Int, minute: Int) = setTime(context, KEY_START, hour, minute)
    fun setScheduleEnd(context: Context, hour: Int, minute: Int) = setTime(context, KEY_END, hour, minute)

    private fun getTime(context: Context, key: String, fallback: Int): Pair<Int, Int> {
        val value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(key, fallback)
        return Pair(value / 60, value % 60)
    }
    private fun setTime(context: Context, key: String, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(key, hour * 60 + minute).apply()
        if (isScheduleEnabled(context)) ScheduleReceiver.scheduleNext(context)
    }

    fun isAllowed(context: Context, incoming: String?): Boolean {
        val candidate = incoming?.let(::normalize).orEmpty()
        if (candidate.isBlank()) return false
        return getNumbers(context).any { normalize(it) == candidate }
    }
}
