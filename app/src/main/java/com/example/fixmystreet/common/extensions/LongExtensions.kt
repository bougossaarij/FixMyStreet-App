package com.example.fixmystreet.common.extensions

import java.text.DateFormat
import java.util.Date
import java.util.Locale

private const val MILLIS_PER_DAY = 86_400_000L

/** Date lisible selon la langue de l'appareil (ex. 23 nov. 2026). */
fun Long.toDisplayDate(): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(this))
/** Date et heure lisibles selon la langue de l'appareil (ex. 23 nov. 2026, 14:30). */
fun Long.toDisplayDateTime(): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(Date(this))

/** Nombre de jours entiers écoulés depuis cet instant (en millisecondes). */
fun Long.ageInDays(now: Long = System.currentTimeMillis()): Int =
    ((now - this) / MILLIS_PER_DAY).toInt().coerceAtLeast(0)