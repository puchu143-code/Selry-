package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, salary: Double, joiningDay: Int) -> Unit
) {
    var name by remember { mutableStateOf(profile.employeeName) }
    var salaryStr by remember { mutableStateOf(profile.monthlySalary.toInt().toString()) }
    var joiningDayStr by remember { mutableStateOf(profile.joiningDate.toString()) }

    var nameError by remember { mutableStateOf(false) }
    var salaryError by remember { mutableStateOf(false) }
    var joiningDayError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonBlue, RoundedCornerShape(16.dp))
                .background(SurfaceDark, RoundedCornerShape(16.dp))
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Settings",
                        tint = NeonBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Edit Employee Profile",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(color = NeonBlue.copy(alpha = 0.3f), thickness = 1.dp)

                // Employee Name
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Employee Name",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = it.trim().isEmpty()
                        },
                        isError = nameError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = TextMuted,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorBorderColor = NeonRed
                        ),
                        singleLine = true,
                        placeholder = { Text("Enter employee name", color = TextMuted) }
                    )
                    if (nameError) {
                        Text("Name cannot be empty", color = NeonRed, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                // Monthly Salary
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Monthly Salary (₹)",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = salaryStr,
                        onValueChange = {
                            salaryStr = it
                            val parsed = it.toDoubleOrNull()
                            salaryError = parsed == null || parsed <= 0
                        },
                        isError = salaryError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_salary_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = TextMuted,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorBorderColor = NeonRed
                        ),
                        singleLine = true,
                        placeholder = { Text("Enter salary, e.g. 30000", color = TextMuted) }
                    )
                    if (salaryError) {
                        Text("Enter a valid positive salary", color = NeonRed, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                // Joining Date of the Month
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Salary Cycle Start Day (Joining Date)",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Cycle runs from this day to day ${if (joiningDayStr.toIntOrNull() != null) (joiningDayStr.toInt() - 1 + 31) % 31 else 11} of next month",
                        color = TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = joiningDayStr,
                        onValueChange = {
                            joiningDayStr = it
                            val day = it.toIntOrNull()
                            joiningDayError = day == null || day !in 1..31
                        },
                        isError = joiningDayError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_joining_day_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = TextMuted,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorBorderColor = NeonRed
                        ),
                        singleLine = true,
                        placeholder = { Text("Enter day of month (1-31)", color = TextMuted) }
                    )
                    if (joiningDayError) {
                        Text("Enter a valid day of the month (1 to 31)", color = NeonRed, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_dialog_cancel"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        border = BorderStroke(1.dp, TextMuted)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val finalSalary = salaryStr.toDoubleOrNull() ?: profile.monthlySalary
                            val finalDay = joiningDayStr.toIntOrNull() ?: profile.joiningDate
                            if (name.trim().isNotEmpty() && finalSalary > 0 && finalDay in 1..31) {
                                onSave(name, finalSalary, finalDay)
                            }
                        },
                        enabled = !nameError && !salaryError && !joiningDayError && name.trim().isNotEmpty() && salaryStr.isNotEmpty() && joiningDayStr.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_dialog_save"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonBlue,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Save Details", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
