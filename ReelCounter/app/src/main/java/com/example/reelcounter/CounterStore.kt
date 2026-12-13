package com.example.reelcounter

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

object CounterStore {
    private const val PREFS_NAME = "reel_counter_prefs"

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // A new date string means a new key, so the count rolls over to 0 at midnight.
    private fun todayKey(): String = "count_" + LocalDate.now().toString()

    fun today(context: Context): Int = prefs(context).getInt(todayKey(), 0)

    fun increment(context: Context): Int {
        val next = today(context) + 1
        prefs(context).edit().putInt(todayKey(), next).apply()
        return next
    }

    fun reset(context: Context) {
        prefs(context).edit().putInt(todayKey(), 0).apply()
    }
}
