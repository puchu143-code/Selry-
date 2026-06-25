package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SalaryViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: SalaryViewModel = viewModel()
                
                // Active tab state
                var selectedTab by remember { mutableIntStateOf(0) }
                
                // Profile Edit Dialog visibility
                var showProfileDialog by remember { mutableStateOf(false) }

                // States from ViewModel
                val profile by viewModel.userProfile.collectAsStateWithLifecycle()
                val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
                val attendanceList by viewModel.allAttendance.collectAsStateWithLifecycle()
                val advancesList by viewModel.allAdvances.collectAsStateWithLifecycle()
                val summaryData by viewModel.summaryState.collectAsStateWithLifecycle()
                
                val calendarMonth by viewModel.calendarMonth.collectAsStateWithLifecycle()
                val calendarYear by viewModel.calendarYear.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Immersive UI Custom Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BackgroundDark)
                                .statusBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                                .testTag("app_top_bar"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (selectedTab) {
                                        0 -> "ATTENDANCE PRO"
                                        1 -> "TRACKER HISTORY"
                                        2 -> "ADVANCES PORTAL"
                                        else -> "FINANCIAL STATEMENT"
                                    },
                                    color = NeonBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Text(
                                    text = when (selectedTab) {
                                        0 -> {
                                            if (summaryData.startDate.isNotEmpty() && summaryData.endDate.isNotEmpty()) {
                                                "Pay Cycle ${com.example.data.DateUtils.formatToReadable(summaryData.startDate)} - ${com.example.data.DateUtils.formatToReadable(summaryData.endDate)}"
                                            } else {
                                                "Current Active Cycle"
                                            }
                                        }
                                        1 -> "Calendar & Penalties"
                                        2 -> "Draw Salary Advances"
                                        else -> "Employee Monthly Payslip"
                                    },
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Light
                                )
                            }
                            
                            // Immersive Profile Avatar Button with Neon green border & shadow glow
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceDark)
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), CircleShape)
                                    .clickable { showProfileDialog = true }
                                    .testTag("avatar_profile_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Edit Profile Badge",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = BackgroundDark,
                            tonalElevation = 8.dp,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("app_bottom_bar")
                        ) {
                            // Tab 1: Dashboard
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Dashboard"
                                    )
                                },
                                label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = NeonBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = NeonBlue
                                ),
                                modifier = Modifier.testTag("tab_button_dashboard")
                            )

                            // Tab 2: Calendar
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Calendar"
                                    )
                                },
                                label = { Text("Calendar", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = NeonBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = NeonBlue
                                ),
                                modifier = Modifier.testTag("tab_button_calendar")
                            )

                            // Tab 3: Advances
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Advances"
                                    )
                                },
                                label = { Text("Advances", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = NeonBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = NeonBlue
                                ),
                                modifier = Modifier.testTag("tab_button_advances")
                            )

                            // Tab 4: Summary
                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Summary"
                                    )
                                },
                                label = { Text("Summary", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = NeonBlue,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = NeonBlue
                                ),
                                modifier = Modifier.testTag("tab_button_summary")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BackgroundDark)
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> DashboardTab(
                                profile = profile,
                                selectedDate = selectedDate,
                                attendanceList = attendanceList,
                                summaryData = summaryData,
                                onSelectDate = { viewModel.selectDate(it) },
                                onMarkAttendance = { viewModel.markAttendance(it) },
                                onClearAttendance = { viewModel.removeAttendanceForDate(it) },
                                onEditProfileClick = { showProfileDialog = true }
                            )
                            1 -> CalendarTab(
                                attendanceList = attendanceList,
                                historyItems = summaryData.historyItems,
                                selectedDate = selectedDate,
                                calendarYear = calendarYear,
                                calendarMonth = calendarMonth,
                                onSelectDate = { viewModel.selectDate(it) },
                                onMarkAttendance = { viewModel.markAttendance(it) },
                                onClearAttendance = { viewModel.removeAttendanceForDate(it) },
                                onMonthYearChange = { month, year -> viewModel.setCalendarMonthYear(month, year) }
                            )
                            2 -> AdvancesTab(
                                advancesList = summaryData.advancesInCycle,
                                selectedDate = selectedDate,
                                onAddAdvance = { amount, reason -> viewModel.addAdvance(amount, reason) },
                                onDeleteAdvance = { id -> viewModel.deleteAdvance(id) }
                            )
                            3 -> SummaryTab(
                                summaryData = summaryData,
                                onResetData = { viewModel.resetAllData() }
                            )
                        }
                    }

                    // Dialog to Edit Profile
                    if (showProfileDialog) {
                        ProfileEditDialog(
                            profile = profile,
                            onDismiss = { showProfileDialog = false },
                            onSave = { name, salary, joiningDay ->
                                viewModel.updateProfile(name, salary, joiningDay)
                                showProfileDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}
