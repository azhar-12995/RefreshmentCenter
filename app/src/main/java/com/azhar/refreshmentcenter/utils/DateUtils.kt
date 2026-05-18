package com.azhar.refreshmentcenter.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val shortFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    fun format(timestamp: Long): String =
        if (timestamp <= 0L) "-" else fmt.format(Date(timestamp))

    fun short(timestamp: Long): String =
        if (timestamp <= 0L) "-" else shortFmt.format(Date(timestamp))

    fun isToday(timestamp: Long): Boolean {
        if (timestamp <= 0L) return false
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestamp))
        return today == date
    }
}

