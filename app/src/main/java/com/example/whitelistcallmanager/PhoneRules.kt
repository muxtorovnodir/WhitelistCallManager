package com.example.whitelistcallmanager

import android.content.Context

internal object PhoneRules {
    private const val PREFS = "call_guard_settings"
    private const val KEY_NUMBERS = "allowed_numbers"
    private const val KEY_ENABLED = "filter_enabled"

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

    fun addNumber(context: Context, raw: String): Boolean {
        val number = normalize(raw)
        if (number.length !in 9..15) return false
        val updated = getNumbers(context).toMutableSet()
        updated.add(number)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_NUMBERS, updated).apply()
        return true
    }

    fun removeNumber(context: Context, number: String) {
        val updated = getNumbers(context).toMutableSet()
        updated.remove(number)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_NUMBERS, updated).apply()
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
        return getNumbers(context).any { normalize(it) == candidate }
    }
}
