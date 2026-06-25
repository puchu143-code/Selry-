package com.example.data

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val readableDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.US)

    fun getTodayDateString(): String {
        return dbDateFormat.format(Date())
    }

    fun formatToReadable(dateStr: String): String {
        return try {
            val date = dbDateFormat.parse(dateStr)
            readableDateFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatToMonthYear(dateStr: String): String {
        return try {
            val date = dbDateFormat.parse(dateStr)
            monthYearFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatCalendarToDb(calendar: Calendar): String {
        return dbDateFormat.format(calendar.time)
    }

    fun parseDbDate(dateStr: String): Calendar {
        val cal = Calendar.getInstance()
        try {
            val date = dbDateFormat.parse(dateStr)
            if (date != null) {
                cal.time = date
            }
        } catch (e: Exception) {
            // keep default
        }
        return cal
    }

    fun getCycleRange(joiningDay: Int, refDateStr: String): Pair<String, String> {
        val refCal = parseDbDate(refDateStr)
        
        // Let's find the start date of the cycle
        val startCal = refCal.clone() as Calendar
        startCal.set(Calendar.HOUR_OF_DAY, 0)
        startCal.set(Calendar.MINUTE, 0)
        startCal.set(Calendar.SECOND, 0)
        startCal.set(Calendar.MILLISECOND, 0)

        // Set day to joiningDay
        val maxDaysInMonth = startCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val targetDay = if (joiningDay > maxDaysInMonth) maxDaysInMonth else joiningDay
        startCal.set(Calendar.DAY_OF_MONTH, targetDay)

        // If the start date is AFTER the reference date, then the cycle actually started in the previous month!
        if (startCal.after(refCal)) {
            startCal.add(Calendar.MONTH, -1)
            // Re-adjust day in case previous month has fewer days
            val prevMaxDays = startCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val prevTargetDay = if (joiningDay > prevMaxDays) prevMaxDays else joiningDay
            startCal.set(Calendar.DAY_OF_MONTH, prevTargetDay)
        }

        // End date is (Start Date + 1 Month) - 1 Day
        val endCal = startCal.clone() as Calendar
        endCal.add(Calendar.MONTH, 1)
        endCal.add(Calendar.DAY_OF_MONTH, -1)

        return Pair(dbDateFormat.format(startCal.time), dbDateFormat.format(endCal.time))
    }

    fun isDateInCycle(dateStr: String, startDateStr: String, endDateStr: String): Boolean {
        return dateStr in startDateStr..endDateStr
    }

    fun getDaysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getStartDayOfWeek(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        // Calendar.DAY_OF_WEEK: Sunday is 1, Monday is 2, ..., Saturday is 7
        // Let's convert so Monday is 0, Tuesday is 1, ..., Sunday is 6
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        return when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }
}
