package com.sid.spendani.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.LocaleListCompat
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.abs

const val CURRENCY_SYMBOL = "৳"

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** Formats an amount as BDT, using Bengali digits when the locale is Bengali. */
fun formatMoney(amount: Double, locale: Locale): String {
    val nf = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    val body = CURRENCY_SYMBOL + nf.format(abs(amount))
    return if (amount < 0) "−$body" else body
}

fun formatDate(millis: Long, locale: Locale): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale)
                .withDecimalStyle(DecimalStyle.of(locale))
        )

fun formatMonth(month: YearMonth, locale: Locale): String =
    month.atDay(1).format(
        DateTimeFormatter.ofPattern("MMMM yyyy", locale).withDecimalStyle(DecimalStyle.of(locale))
    )

/** Plain editable number text (no grouping), e.g. 1200 or 12.5. */
fun formatPlain(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()

/** Parses typed amounts, accepting both Latin and Bengali digits. Returns null if invalid. */
fun parseAmount(text: String): Double? {
    val sb = StringBuilder()
    for (c in text.trim()) {
        val d = Character.digit(c, 10)
        when {
            d >= 0 -> sb.append(d)
            c == '.' -> sb.append('.')
        }
    }
    val value = sb.toString().toDoubleOrNull() ?: return null
    return if (value.isFinite() && value < 1.0E11) value else null
}

fun startOfTodayMillis(): Long = startOfDayMillis(LocalDate.now())

fun startOfDayMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

/** The Material date picker works in UTC midnight; convert to and from local start-of-day. */
fun toPickerMillis(localDayStart: Long): Long {
    val date = Instant.ofEpochMilli(localDayStart).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

fun fromPickerMillis(utcMillis: Long): Long {
    val date = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
    return startOfDayMillis(date)
}

/** Switches the app language ("en" or "bn"); AppCompat recreates the activity. */
fun setAppLanguage(tag: String) {
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
}
