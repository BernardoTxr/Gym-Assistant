package com.bernardotxr.gymassistant.data

import java.util.Locale
import kotlin.math.roundToLong

object Metrics {
    fun number(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    fun distanceMeters(km: String): Long? = number(km)?.let { (it * 1000).roundToLong().takeIf { n -> n > 0 } }
    fun weightGrams(kg: String): Long? = number(kg)?.let { (it * 1000).roundToLong().takeIf { n -> n > 0 } }
    fun pace(seconds: Long, meters: Long): String {
        if (seconds <= 0 || meters <= 0) return "—"
        val secPerKm = (seconds.toDouble() * 1000 / meters).roundToLong()
        return String.format(Locale.US, "%d:%02d", secPerKm / 60, secPerKm % 60)
    }
    fun duration(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s) else String.format(Locale.US, "%d:%02d", m, s)
    }
    fun km(meters: Long): String = String.format(Locale.US, "%.2f", meters / 1000.0).trimEnd('0').trimEnd('.')
    fun kg(grams: Long): String = String.format(Locale.US, "%.3f", grams / 1000.0).trimEnd('0').trimEnd('.')
    fun speed(seconds: Long, meters: Long): String = if (seconds <= 0 || meters <= 0) "—" else String.format(Locale.US, "%.1f", meters * 3.6 / seconds)
}
