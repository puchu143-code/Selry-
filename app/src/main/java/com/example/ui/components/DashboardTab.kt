package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceRecord
import com.example.data.DateUtils
import com.example.data.UserProfile
import com.example.ui.SummaryData
import com.example.ui.theme.*
import java.util.*

@Composable
fun DashboardTab(
    profile: UserProfile,
    selectedDate: String,
    attendanceList: List<AttendanceRecord>,
    summaryData: SummaryData,
    onSelectDate: (String) -> Unit,
    onMarkAttendance: (String) -> Unit,
    onClearAttendance: (String) -> Unit,
    onEditProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    // Find current marked status for selected date
    val currentRecord = attendanceList.find { it.date == selectedDate }
    val currentStatus = currentRecord?.status // "FULL_DAY", "HALF_DAY", "ABSENT"

    // Calculate daily wage for display (30 day model)
    val dailyWage = profile.monthlySalary / 30.0

    // DatePickerDialog config
    val calendar = DateUtils.parseDbDate(selectedDate)
    val datePickerDialog = remember(selectedDate) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth)
                onSelectDate(DateUtils.formatCalendarToDb(cal))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Employee Info Summary Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(NeonBlue, NeonGreen.copy(alpha = 0.5f))),
                    shape = RoundedCornerShape(16.dp)
                )
                .background(SurfaceDark, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Profile Avatar Placeholder
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(BlueScrim)
                            .border(1.dp, NeonBlue, CircleShape)
                            .clickable { onEditProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Employee Avatar",
                            tint = NeonBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = profile.employeeName,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Monthly: ₹${profile.monthlySalary.toInt()}",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(TextMuted)
                            )
                            Text(
                                text = "Cycle Day: ${profile.joiningDate}th",
                                color = NeonBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onEditProfileClick,
                    modifier = Modifier
                        .size(44.dp)
                        .background(SurfaceCardDark, RoundedCornerShape(8.dp))
                        .testTag("edit_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = NeonBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Selected Date Row Details Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, SurfaceCardDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Selected Date for Tracking",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                        .border(1.dp, SurfaceCardDark, RoundedCornerShape(12.dp))
                        .background(SurfaceCardDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("date_picker_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Calendar Icon",
                            tint = NeonBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = DateUtils.formatToReadable(selectedDate),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Change",
                            color = NeonBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Arrow Drop Down",
                            tint = NeonBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Status Indicator Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (currentStatus) {
                                "FULL_DAY" -> GreenScrim
                                "HALF_DAY" -> YellowScrim
                                "ABSENT" -> RedScrim
                                else -> SurfaceCardDark.copy(alpha = 0.3f)
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = when (currentStatus) {
                                "FULL_DAY" -> Icons.Default.CheckCircle
                                "HALF_DAY" -> Icons.Default.Info
                                "ABSENT" -> Icons.Default.Warning
                                else -> Icons.Default.DateRange
                            },
                            contentDescription = "Status Icon",
                            tint = when (currentStatus) {
                                "FULL_DAY" -> NeonGreen
                                "HALF_DAY" -> NeonYellow
                                "ABSENT" -> NeonRed
                                else -> TextMuted
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (currentStatus) {
                                "FULL_DAY" -> "Status: Full Day (No deduction)"
                                "HALF_DAY" -> "Status: Half Day (-₹${String.format("%.2f", dailyWage * 0.5)})"
                                "ABSENT" -> "Status: Absent (-₹${String.format("%.2f", dailyWage)})"
                                else -> "Status: Attendance Not Marked"
                            },
                            color = when (currentStatus) {
                                "FULL_DAY" -> NeonGreen
                                "HALF_DAY" -> NeonYellow
                                "ABSENT" -> NeonRed
                                else -> TextSecondary
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Marking Container Card (Beautiful 32dp rounded corner card matching Immersive HTML design)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark, RoundedCornerShape(32.dp))
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), RoundedCornerShape(32.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header of Marking Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MARK ATTENDANCE",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                when (currentStatus) {
                                    "FULL_DAY" -> NeonGreen.copy(alpha = 0.2f)
                                    "HALF_DAY" -> NeonYellow.copy(alpha = 0.2f)
                                    "ABSENT" -> NeonRed.copy(alpha = 0.2f)
                                    else -> Color.White.copy(alpha = 0.05f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when (currentStatus) {
                                "FULL_DAY" -> "MARKED: FULL DAY"
                                "HALF_DAY" -> "MARKED: HALF DAY"
                                "ABSENT" -> "MARKED: ABSENT"
                                else -> "NOT MARKED"
                            },
                            color = when (currentStatus) {
                                "FULL_DAY" -> NeonGreen
                                "HALF_DAY" -> NeonYellow
                                "ABSENT" -> NeonRed
                                else -> TextMuted
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Vertical List of custom tactile buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Full Day Option Button
                    val isFullSelected = currentStatus == "FULL_DAY"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isFullSelected) GreenScrim else SurfaceCardDark)
                            .border(
                                width = if (isFullSelected) 2.dp else 1.dp,
                                color = if (isFullSelected) NeonGreen else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onMarkAttendance("FULL_DAY") }
                            .padding(12.dp)
                            .testTag("mark_full_day"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonGreen.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Full Day Icon",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Full Day",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Deduction: ₹0.00",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Select",
                            tint = if (isFullSelected) NeonGreen else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // 2. Half Day Option Button
                    val isHalfSelected = currentStatus == "HALF_DAY"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isHalfSelected) YellowScrim else SurfaceCardDark)
                            .border(
                                width = if (isHalfSelected) 2.dp else 1.dp,
                                color = if (isHalfSelected) NeonYellow else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onMarkAttendance("HALF_DAY") }
                            .padding(12.dp)
                            .testTag("mark_half_day"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonYellow.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Half Day Icon",
                                    tint = NeonYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Half Day",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Deduction: -₹${String.format("%,.2f", dailyWage * 0.5)}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Select",
                            tint = if (isHalfSelected) NeonYellow else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // 3. Absent Option Button
                    val isAbsentSelected = currentStatus == "ABSENT"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isAbsentSelected) RedScrim else SurfaceCardDark)
                            .border(
                                width = if (isAbsentSelected) 2.dp else 1.dp,
                                color = if (isAbsentSelected) NeonRed else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onMarkAttendance("ABSENT") }
                            .padding(12.dp)
                            .testTag("mark_absent"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonRed.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Absent Icon",
                                    tint = NeonRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Absent",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Deduction: -₹${String.format("%,.2f", dailyWage)}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Select",
                            tint = if (isAbsentSelected) NeonRed else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Clear Marking Action (Only shown when a status is marked)
        AnimatedVisibility(
            visible = currentStatus != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Button(
                onClick = { onClearAttendance(selectedDate) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(BorderStroke(1.dp, NeonRed.copy(alpha = 0.3f)), RoundedCornerShape(12.dp))
                    .testTag("clear_attendance"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = NeonRed
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Clear",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete / Clear Marking", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        // Immersive Quick Stats Row (2-Column Grid as in HTML template)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Net Earnings Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(SurfaceDark, RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "NET EARNINGS",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "₹${String.format("%,.0f", summaryData.netPayment)}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    // Simple progress bar
                    Spacer(modifier = Modifier.height(10.dp))
                    val progress = if (profile.monthlySalary > 0) {
                        (summaryData.netPayment / profile.monthlySalary).coerceIn(0.0, 1.0).toFloat()
                    } else 0f
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(NeonBlue)
                        )
                    }
                }
            }

            // Advances Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(SurfaceDark, RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ADVANCES DRAWN",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "₹${String.format("%,.0f", summaryData.totalAdvances)}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${summaryData.advancesInCycle.size} record(s)",
                        color = if (summaryData.totalAdvances > 0) NeonRed else TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Quick Recent Dates Reel
        Text(
            text = "Quick Select Past 7 Days",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )

        val recentDates = remember {
            val list = mutableListOf<String>()
            val cal = Calendar.getInstance()
            // generate past 7 days
            for (i in 0..6) {
                list.add(DateUtils.formatCalendarToDb(cal))
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            list
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(recentDates) { dateStr ->
                val isSelected = dateStr == selectedDate
                val markedStatus = attendanceList.find { it.date == dateStr }?.status
                val parsedCal = DateUtils.parseDbDate(dateStr)
                val dayName = when (parsedCal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> "Sun"
                    Calendar.MONDAY -> "Mon"
                    Calendar.TUESDAY -> "Tue"
                    Calendar.WEDNESDAY -> "Wed"
                    Calendar.THURSDAY -> "Thu"
                    Calendar.FRIDAY -> "Fri"
                    Calendar.SATURDAY -> "Sat"
                    else -> ""
                }
                val dayOfMonth = parsedCal.get(Calendar.DAY_OF_MONTH).toString()

                Column(
                    modifier = Modifier
                        .width(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) NeonBlue.copy(alpha = 0.1f)
                            else SurfaceDark
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) NeonBlue else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectDate(dateStr) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dayName,
                        color = if (isSelected) NeonBlue else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    Text(
                        text = dayOfMonth,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    
                    // Small status dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when (markedStatus) {
                                    "FULL_DAY" -> NeonGreen
                                    "HALF_DAY" -> NeonYellow
                                    "ABSENT" -> NeonRed
                                    else -> Color.Transparent
                                }
                            )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
