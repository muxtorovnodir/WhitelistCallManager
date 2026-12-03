package com.example.whitelistcallmanager

import android.content.Context

internal object PhoneRules {
    private const val PREFS = "whitelist_settings"
    private const val KEY_NUMBERS = "allowed_numbers"
    private const val KEY_ENABLED = "filter_enabled"

    fun normalize(raw: String): String {
        var digits = raw.filter { it.isDigit() }
        if (digits.startsWith("00")) digits = digits.drop(2)
        return digits
    }

    fun getNumbers(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_NUMBERS, emptySet())
            ?.toSet() ?: emptySet()

    fun addNumber(context: Context, raw: String): Boolean {
        val number = normalize(raw)
        if (number.length < 7) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val updated = getNumbers(context).toMutableSet()
        updated.add(number)
        prefs.edit().putStringSet(KEY_NUMBERS, updated).apply()
        return true
    }

    fun removeNumber(context: Context, number: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val updated = getNumbers(context).toMutableSet()
        updated.remove(number)
        prefs.edit().putStringSet(KEY_NUMBERS, updated).apply()
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun isAllowed(context: Context, incoming: String?): Boolean {
        val candidate = incoming?.let(::normalize).orEmpty()
        if (candidate.isBlank()) return false
        return getNumbers(context).any { saved ->
            // Exact match is safest. Also accept the same number with a leading
            // international dialing prefix removed by normalize().
            candidate == saved
        }
    }
}
