package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceRecord
import com.example.data.DateUtils
import com.example.ui.CycleHistoryItem
import com.example.ui.theme.*
import java.util.*

@Composable
fun CalendarTab(
    attendanceList: List<AttendanceRecord>,
    historyItems: List<CycleHistoryItem>,
    selectedDate: String,
    calendarYear: Int,
    calendarMonth: Int,
    onSelectDate: (String) -> Unit,
    onMarkAttendance: (String) -> Unit,
    onClearAttendance: (String) -> Unit,
    onMonthYearChange: (month: Int, year: Int) -> Unit
) {
    // Current date selected status
    val currentRecordForSelected = attendanceList.find { it.date == selectedDate }
    val currentStatus = currentRecordForSelected?.status

    // Grid details
    val daysInMonth = DateUtils.getDaysInMonth(calendarYear, calendarMonth)
    val startDayOfWeek = DateUtils.getStartDayOfWeek(calendarYear, calendarMonth) // 0 for Mon, 6 for Sun
    
    val totalCells = startDayOfWeek + daysInMonth
    val weeksCount = (totalCells + 6) / 7

    val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Month / Year Header Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    var newMonth = calendarMonth - 1
                    var newYear = calendarYear
                    if (newMonth < 0) {
                        newMonth = 11
                        newYear -= 1
                    }
                    onMonthYearChange(newMonth, newYear)
                },
                modifier = Modifier
                    .background(SurfaceCardDark, RoundedCornerShape(8.dp))
                    .testTag("prev_month_button")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Previous Month",
                    tint = NeonBlue
                )
            }

            Text(
                text = "${monthNames[calendarMonth]} $calendarYear",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    var newMonth = calendarMonth + 1
                    var newYear = calendarYear
                    if (newMonth > 11) {
                        newMonth = 0
                        newYear += 1
                    }
                    onMonthYearChange(newMonth, newYear)
                },
                modifier = Modifier
                    .background(SurfaceCardDark, RoundedCornerShape(8.dp))
                    .testTag("next_month_button")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Next Month",
                    tint = NeonBlue
                )
            }
        }

        // Calendar Grid Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, SurfaceCardDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Weekday Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val weekdays = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    weekdays.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Divider(color = SurfaceCardDark, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))

                // Calendar Days Grid
                for (weekIndex in 0 until weeksCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (dayOfWeek in 0..6) {
                            val cellIndex = weekIndex * 7 + dayOfWeek
                            val dayNumber = cellIndex - startDayOfWeek + 1

                            if (dayNumber in 1..daysInMonth) {
                                // Construct date string for the cell
                                val cal = Calendar.getInstance()
                                cal.set(Calendar.YEAR, calendarYear)
                                cal.set(Calendar.MONTH, calendarMonth)
                                cal.set(Calendar.DAY_OF_MONTH, dayNumber)
                                val cellDateStr = DateUtils.formatCalendarToDb(cal)
                                
                                val isCellSelected = cellDateStr == selectedDate
                                val record = attendanceList.find { it.date == cellDateStr }
                                val status = record?.status

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCellSelected -> NeonBlue.copy(alpha = 0.2f)
                                                status == "FULL_DAY" -> GreenScrim
                                                status == "HALF_DAY" -> YellowScrim
                                                status == "ABSENT" -> RedScrim
                                                else -> Color.Transparent
                                            }
                                        )
                                        .border(
                                            width = if (isCellSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isCellSelected -> NeonBlue
                                                status == "FULL_DAY" -> NeonGreen.copy(alpha = 0.5f)
                                                status == "HALF_DAY" -> NeonYellow.copy(alpha = 0.5f)
                                                status == "ABSENT" -> NeonRed.copy(alpha = 0.5f)
                                                else -> Color.Transparent
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectDate(cellDateStr) }
                                        .testTag("calendar_day_$dayNumber"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        color = when {
                                            isCellSelected -> NeonBlue
                                            status == "FULL_DAY" -> NeonGreen
                                            status == "HALF_DAY" -> NeonYellow
                                            status == "ABSENT" -> NeonRed
                                            else -> Color.White
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = if (isCellSelected || status != null) FontWeight.ExtraBold else FontWeight.Normal
                                    )
                                }
                            } else {
                                // Empty cell
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Action Drawer (inline status editing for selected calendar date)
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + expandVertically(),
            exit = shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Marking Status for ${DateUtils.formatToReadable(selectedDate)}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val actions = listOf(
                            Triple("FULL_DAY", "Full", NeonGreen),
                            Triple("HALF_DAY", "Half", NeonYellow),
                            Triple("ABSENT", "Absent", NeonRed)
                        )

                        actions.forEach { (type, label, color) ->
                            val isActive = currentStatus == type
                            Button(
                                onClick = { onMarkAttendance(type) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("calendar_action_$type"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isActive) color.copy(alpha = 0.2f) else SurfaceCardDark,
                                    contentColor = color
                                ),
                                border = BorderStroke(1.dp, if (isActive) color else Color.Transparent),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (currentStatus != null) {
                            IconButton(
                                onClick = { onClearAttendance(selectedDate) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(NeonRed.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .border(1.dp, NeonRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .testTag("calendar_action_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Clear Marking",
                                    tint = NeonRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // History Panel section (Absent & Half Day list with loss values)
        Text(
            text = "Active Cycle Penalty History",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )

        if (historyItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, SurfaceCardDark, RoundedCornerShape(12.dp))
                    .background(SurfaceDark, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "No Penalties",
                        tint = NeonGreen,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Perfect Cycle! No Deductions.",
                        color = NeonGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "No absent or half-day instances recorded for the current salary cycle.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("penalty_history_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historyItems) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDate(item.date) },
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, SurfaceCardDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.status == "Absent") RedScrim else YellowScrim
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.status == "Absent") Icons.Default.Warning else Icons.Default.Info,
                                        contentDescription = item.status,
                                        tint = if (item.status == "Absent") NeonRed else NeonYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = DateUtils.formatToReadable(item.date),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (item.status == "Absent") "Absent (Full Deduction)" else "Half Day (Half Deduction)",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "-₹${String.format("%.2f", item.loss)}",
                                    color = NeonRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Loss",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
