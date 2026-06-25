package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SalaryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SalaryRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SalaryRepository(database.appDao())
        
        // Initialize default profile if none exists
        viewModelScope.launch {
            repository.userProfile.first().let { profile ->
                if (profile == null) {
                    repository.insertUserProfile(UserProfile())
                }
            }
        }
    }

    // Expose flows from Repository
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val allAttendance: StateFlow<List<AttendanceRecord>> = repository.allAttendance
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allAdvances: StateFlow<List<AdvanceRecord>> = repository.allAdvances
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Selected Date on Dashboard (defaults to today)
    private val _selectedDate = MutableStateFlow(DateUtils.getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Selected month and year for calendar view grid (independent from active salary cycle filter)
    private val _calendarYear = MutableStateFlow(2026)
    val calendarYear: StateFlow<Int> = _calendarYear.asStateFlow()

    private val _calendarMonth = MutableStateFlow(5) // June is 5 (0-indexed Calendar.MONTH)
    val calendarMonth: StateFlow<Int> = _calendarMonth.asStateFlow()

    init {
        // Set initial calendar month and year to match today's date
        val todayCal = DateUtils.parseDbDate(DateUtils.getTodayDateString())
        _calendarYear.value = todayCal.get(java.util.Calendar.YEAR)
        _calendarMonth.value = todayCal.get(java.util.Calendar.MONTH)
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun setCalendarMonthYear(month: Int, year: Int) {
        _calendarMonth.value = month
        _calendarYear.value = year
    }

    // Salary Cycle calculations and active filters
    val activeCycleRange: StateFlow<Pair<String, String>> = combine(
        userProfile,
        _selectedDate
    ) { profile, date ->
        DateUtils.getCycleRange(profile.joiningDate, date)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Pair("", "")
    )

    // UI Calculations based on active cycle
    val summaryState: StateFlow<SummaryData> = combine(
        userProfile,
        allAttendance,
        allAdvances,
        activeCycleRange
    ) { profile, attendanceList, advancesList, range ->
        val (start, end) = range
        if (start.isEmpty() || end.isEmpty()) {
            return@combine SummaryData()
        }

        val dailyWage = profile.monthlySalary / 30.0

        // Filter attendance in active cycle
        val attendanceInCycle = attendanceList.filter {
            it.date in start..end
        }

        var absentCount = 0
        var halfDayCount = 0
        val historyItems = mutableListOf<CycleHistoryItem>()

        attendanceInCycle.forEach { record ->
            when (record.status) {
                "ABSENT" -> {
                    absentCount++
                    val loss = dailyWage * 1.0
                    historyItems.add(
                        CycleHistoryItem(
                            date = record.date,
                            status = "Absent",
                            loss = loss
                        )
                    )
                }
                "HALF_DAY" -> {
                    halfDayCount++
                    val loss = dailyWage * 0.5
                    historyItems.add(
                        CycleHistoryItem(
                            date = record.date,
                            status = "Half Day",
                            loss = loss
                        )
                    )
                }
            }
        }

        // Sort cycle history items descending by date
        historyItems.sortByDescending { it.date }

        val totalAbsentDeduction = absentCount * dailyWage * 1.0
        val totalHalfDayDeduction = halfDayCount * dailyWage * 0.5
        val totalDeductions = totalAbsentDeduction + totalHalfDayDeduction

        // Filter advances in active cycle
        val advancesInCycle = advancesList.filter {
            it.date in start..end
        }
        val totalAdvances = advancesInCycle.sumOf { it.amount }

        val netPayment = profile.monthlySalary - totalDeductions - totalAdvances

        SummaryData(
            employeeName = profile.employeeName,
            monthlySalary = profile.monthlySalary,
            joiningDate = profile.joiningDate,
            startDate = start,
            endDate = end,
            totalAbsentCount = absentCount,
            totalHalfDayCount = halfDayCount,
            totalAbsentDeduction = totalAbsentDeduction,
            totalHalfDayDeduction = totalHalfDayDeduction,
            totalDeductions = totalDeductions,
            totalAdvances = totalAdvances,
            netPayment = netPayment,
            advancesInCycle = advancesInCycle,
            historyItems = historyItems
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SummaryData()
    )

    // Operations
    fun markAttendance(status: String) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value
            if (status == "PRESENT" || status == "FULL_DAY") {
                // Wait! "Full Day" means 0 deduction, but marking it keeps a record of full attendance.
                repository.insertAttendance(AttendanceRecord(dateStr, "FULL_DAY"))
            } else if (status == "HALF_DAY") {
                repository.insertAttendance(AttendanceRecord(dateStr, "HALF_DAY"))
            } else if (status == "ABSENT") {
                repository.insertAttendance(AttendanceRecord(dateStr, "ABSENT"))
            }
        }
    }

    fun removeAttendanceForDate(dateStr: String) {
        viewModelScope.launch {
            repository.deleteAttendanceByDate(dateStr)
        }
    }

    fun addAdvance(amount: Double, reason: String) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value
            repository.insertAdvance(
                AdvanceRecord(
                    amount = amount,
                    reason = reason,
                    date = dateStr
                )
            )
        }
    }

    fun deleteAdvance(id: Int) {
        viewModelScope.launch {
            repository.deleteAdvanceById(id)
        }
    }

    fun updateProfile(name: String, salary: Double, joiningDay: Int) {
        viewModelScope.launch {
            // Clamp joiningDay to valid range 1..31
            val clampedDay = joiningDay.coerceIn(1, 31)
            repository.insertUserProfile(
                UserProfile(
                    id = 1,
                    employeeName = name,
                    monthlySalary = salary,
                    joiningDate = clampedDay
                )
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.clearAllAttendance()
            repository.clearAllAdvances()
            repository.clearUserProfile()
            repository.insertUserProfile(UserProfile()) // Re-create default
            _selectedDate.value = DateUtils.getTodayDateString()
            val todayCal = DateUtils.parseDbDate(DateUtils.getTodayDateString())
            _calendarYear.value = todayCal.get(java.util.Calendar.YEAR)
            _calendarMonth.value = todayCal.get(java.util.Calendar.MONTH)
        }
    }
}

data class CycleHistoryItem(
    val date: String,
    val status: String,
    val loss: Double
)

data class SummaryData(
    val employeeName: String = "John Doe",
    val monthlySalary: Double = 30000.0,
    val joiningDate: Int = 12,
    val startDate: String = "",
    val endDate: String = "",
    val totalAbsentCount: Int = 0,
    val totalHalfDayCount: Int = 0,
    val totalAbsentDeduction: Double = 0.0,
    val totalHalfDayDeduction: Double = 0.0,
    val totalDeductions: Double = 0.0,
    val totalAdvances: Double = 0.0,
    val netPayment: Double = 0.0,
    val advancesInCycle: List<AdvanceRecord> = emptyList(),
    val historyItems: List<CycleHistoryItem> = emptyList()
)
