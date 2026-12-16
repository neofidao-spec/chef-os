package com.chefos.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Time {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }
    private val dateTimeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }

    fun now(): String = dateTimeFmt.format(Date())
    fun today(): String = dateFmt.format(Date())

    fun offsetDays(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return dateFmt.format(cal.time)
    }

    fun addDays(date: String, days: Int): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = format.parse(date) ?: Date()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return dateFmt.format(cal.time)
    }
}
