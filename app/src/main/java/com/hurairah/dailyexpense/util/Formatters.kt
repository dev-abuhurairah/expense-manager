package com.hurairah.dailyexpense.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.round

/**
 * Formatting and calendar utilities compatible with Android API 24+.
 */
object Formatters {

    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    fun formatPkr(amount: Double): String {
        val cleanAmount = if (abs(amount) < 0.005) 0.0 else amount
        val isWhole = abs(cleanAmount - round(cleanAmount)) < 0.005
        val pattern = if (isWhole) "#,##0" else "#,##0.00"
        val formatter = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        return "Rs ${formatter.format(cleanAmount)}"
    }

    fun formatAmountInput(amount: Double): String {
        val isWhole = abs(amount - round(amount)) < 0.005
        return if (isWhole) {
            round(amount).toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
    }

    fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun currentMonthKey(): String {
        return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    }

    fun monthKeyFromDateKey(dateKey: String): String {
        return if (dateKey.length >= 7) dateKey.substring(0, 7) else currentMonthKey()
    }

    fun formatTime(timestampMillis: Long): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestampMillis))
    }

    fun formatDateLabel(dateKey: String): String {
        val today = todayDateKey()
        if (dateKey == today) return "Today"

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        if (dateKey == yesterday) return "Yesterday"

        return formatFullDate(dateKey)
    }

    fun formatFullDate(dateKey: String): String {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateKey) ?: return dateKey
        return SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(date)
    }

    fun formatMonthLabel(monthKey: String): String {
        val parser = SimpleDateFormat("yyyy-MM", Locale.US)
        val date = parser.parse(monthKey) ?: return monthKey
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val parser = SimpleDateFormat("yyyy-MM", Locale.US)
        val date = parser.parse(monthKey) ?: Date()
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.MONTH, deltaMonths)
        return SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    }

    /**
     * Converts a local `yyyy-MM-dd` key to UTC midnight millis expected by Material3 DatePicker.
     */
    fun dateKeyToPickerMillis(dateKey: String): Long {
        val localParser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = localParser.parse(dateKey) ?: Date()
        val localCal = Calendar.getInstance().apply { time = parsed }

        val utcCal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH)
            )
        }
        return utcCal.timeInMillis
    }

    /**
     * Converts Material3 DatePicker UTC midnight millis back into a local `yyyy-MM-dd` key.
     */
    fun pickerMillisToDateKey(utcMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = utcTimeZone
        }
        return formatter.format(Date(utcMillis))
    }

    /**
     * Builds a timestamp whose calendar date matches [dateKey] while preserving the time-of-day
     * from [referenceTimestampMillis] (or the current time if none is given).
     */
    fun buildTimestampForDate(dateKey: String, referenceTimestampMillis: Long = System.currentTimeMillis()): Long {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val targetDate = parser.parse(dateKey) ?: return referenceTimestampMillis

        val targetCal = Calendar.getInstance().apply { time = targetDate }
        val refCal = Calendar.getInstance().apply { timeInMillis = referenceTimestampMillis }

        targetCal.set(Calendar.HOUR_OF_DAY, refCal.get(Calendar.HOUR_OF_DAY))
        targetCal.set(Calendar.MINUTE, refCal.get(Calendar.MINUTE))
        targetCal.set(Calendar.SECOND, refCal.get(Calendar.SECOND))
        targetCal.set(Calendar.MILLISECOND, refCal.get(Calendar.MILLISECOND))
        return targetCal.timeInMillis
    }
}
