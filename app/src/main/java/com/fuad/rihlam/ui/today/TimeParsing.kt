package com.fuad.rihlam.ui.today

import kotlinx.datetime.LocalTime

internal fun parseActionTime(raw: String): LocalTime? {
    if (raw.isBlank()) return null
    val trimmed = raw.trim()
    val segments = trimmed.split(" ")
    val timePart = segments[0]
    val ampm = segments.getOrNull(1)?.uppercase()
    val hm = timePart.split(":")
    if (hm.size != 2) return null
    val h = hm[0].toIntOrNull() ?: return null
    val m = hm[1].toIntOrNull() ?: return null
    val hour24 = when (ampm) {
        "PM" -> if (h == 12) 12 else h + 12
        "AM" -> if (h == 12) 0 else h
        else -> h
    }
    return runCatching { LocalTime(hour24.coerceIn(0, 23), m.coerceIn(0, 59)) }.getOrNull()
}
