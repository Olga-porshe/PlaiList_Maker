
package com.example.plailistmaker.presentation.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun formatTrackTime(millis: Long?): String {
    if (millis == null || millis <= 0) return ""
    val sdf = SimpleDateFormat("mm:ss", Locale.getDefault())
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(millis)
}
