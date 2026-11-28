package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.model.*
import com.example.hallbookingsystem.ui.components.PrimaryButton
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.viewmodel.BookingUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun BookingFormScreen(
    hallId: Long, date: String, startTime: String, endTime: String, user: User, state: BookingUiState,
    onBack: () -> Unit,
    onLoadHalls: () -> Unit,
    onSubmit: (User, Long, String, String, String, String, String, Int, SessionType, String?) -> Unit,
    onClearError: () -> Unit,
    onBookingSuccess: (Long) -> Unit,
) {
    var subject by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf("ICT") }
    var customCourse by rememberSaveable { mutableStateOf("") }
    var academicYear by rememberSaveable { mutableIntStateOf(1) }
    var sessionTypeName by rememberSaveable { mutableStateOf(SessionType.LECTURE.name) }
    var description by rememberSaveable { mutableStateOf("") }
    var courseExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    val hall = state.halls.firstOrNull { it.id == hallId } ?: state.selectedHall?.takeIf { it.id == hallId }
    LaunchedEffect(hallId) { onLoadHalls() }
    LaunchedEffect(hall?.type) { if (hall != null) sessionTypeName = hall.type.name }
    LaunchedEffect(state.bookingSuccessScheduleId) { state.bookingSuccessScheduleId?.let(onBookingSuccess) }

    Column(Modifier.fillMaxSize().background(Color(0xFF242424))) {
        Row(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("‹  Back") }
            Text("Complete Booking", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.fillMaxSize().weight(1f).verticalScroll(rememberScrollState()).imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (hall != null) Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("${hall.name} · ${if (hall.hasAc) "AC" else "Non-AC"} · Capacity ${hall.capacity}", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("${formatDate(date)} · ${formatTime(startTime)} – ${formatTime(endTime)}", color = Color(0xFFBDBDBD))
                    Text("Lecturer: ${user.name}", color = Color(0xFFBDBDBD))
                }
            } else if (state.isLoading) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = PrimaryTeal)
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it; onClearError() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Subject Name") },
                singleLine = true,
                colors = fieldColors(),
            )
            ExposedDropdownMenuBox(expanded = courseExpanded, onExpandedChange = { courseExpanded = it }) {
                OutlinedTextField(value = course, onValueChange = {}, readOnly = true, label = { Text("Course") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(courseExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = fieldColors())
                ExposedDropdownMenu(expanded = courseExpanded, onDismissRequest = { courseExpanded = false }) {
                    listOf("ICT", "Engineering Technology", "Biosystems Technology", "Other").forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { course = option; courseExpanded = false; onClearError() })
                    }
                }
            }
            if (course == "Other") OutlinedTextField(value = customCourse, onValueChange = { customCourse = it; onClearError() }, modifier = Modifier.fillMaxWidth(), label = { Text("Course Name") }, singleLine = true, colors = fieldColors())
            ExposedDropdownMenuBox(expanded = yearExpanded, onExpandedChange = { yearExpanded = it }) {
                OutlinedTextField(value = listOf("1st Year", "2nd Year", "3rd Year", "4th Year")[academicYear - 1], onValueChange = {}, readOnly = true, label = { Text("Academic Year") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(yearExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), colors = fieldColors())
                ExposedDropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }) {
                    (1..4).forEach { year -> DropdownMenuItem(text = { Text(listOf("1st", "2nd", "3rd", "4th")[year - 1]) }, onClick = { academicYear = year; yearExpanded = false }) }
                }
            }
            Text("Session Type", color = Color.White, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SessionType.entries.forEach { type -> Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = sessionTypeName == type.name, onClick = { sessionTypeName = type.name }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryTeal))
                    Text(type.name, color = Color.White)
                } }
            }
            OutlinedTextField(value = description, onValueChange = { description = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Description (optional)") }, minLines = 3, colors = fieldColors())
            state.errorMessage?.let { Text(it, color = Color(0xFFD32F2F)) }
            PrimaryButton("Confirm Booking", enabled = !state.isSubmitting && hall != null) {
                onSubmit(user, hallId, subject, if (course == "Other") customCourse else course, date, startTime, endTime, academicYear, SessionType.valueOf(sessionTypeName), description.takeIf { it.isNotBlank() })
            }
            if (state.isSubmitting) LinearProgressIndicator(Modifier.fillMaxWidth(), color = PrimaryTeal)
        }
    }
}

@Composable private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    focusedBorderColor = PrimaryTeal, unfocusedBorderColor = Color(0xFFBDBDBD),
    focusedLabelColor = PrimaryTeal, unfocusedLabelColor = Color(0xFFBDBDBD), cursorColor = PrimaryTeal,
)

private fun formatDate(date: String): String = runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US)) }.getOrDefault(date)
private fun formatTime(time: String): String = runCatching { LocalTime.parse(time).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)) }.getOrDefault(time)
