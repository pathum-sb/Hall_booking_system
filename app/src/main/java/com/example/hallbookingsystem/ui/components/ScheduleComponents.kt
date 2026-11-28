package com.example.hallbookingsystem.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.model.Schedule
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.util.DateTimeUtils

private val CardDark = Color(0xFF3D3D3D)
private val SecondaryLight = Color(0xFFBDBDBD)

@Composable fun ScheduleCard(schedule: Schedule, onCheckClick: (Long) -> Unit, currentUserId: Long? = null) {
    val dateParts = DateTimeUtils.dashboardDateParts(schedule.date)
    Surface(color = CardDark, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(dateParts.month, color = SecondaryLight, fontSize = 12.sp, maxLines = 1)
                Text(dateParts.day, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(dateParts.year, color = SecondaryLight, fontSize = 12.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(schedule.subject, Modifier.weight(1f), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (currentUserId != null && schedule.bookedByUserId == currentUserId) {
                        Text("My Reservation", color = Color(0xFF81C784), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                Text(DateTimeUtils.formatTimeRange(schedule.startTime, schedule.endTime), color = SecondaryLight, fontSize = 14.sp)
                Text(schedule.hall, color = SecondaryLight, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(DateTimeUtils.formatAcademicYear(schedule.academicYear), color = SecondaryLight, fontSize = 14.sp)
                    Button(onClick = { onCheckClick(schedule.id) }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)) { Text("Check", color = Color.White) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CourseDropdown(courses: List<String>, selectedCourse: String, onCourseSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = remember(courses) { listOf("All Courses") + courses.filterNot { it == "All Courses" } }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(value = selectedCourse, onValueChange = {}, readOnly = true, singleLine = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color(0xFF111111), unfocusedTextColor = Color(0xFF111111), focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = Color.White, unfocusedBorderColor = Color.White, focusedLabelColor = PrimaryTeal, unfocusedLabelColor = Color(0xFF555555)))
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { course -> DropdownMenuItem(text = { Text(course) }, onClick = { onCourseSelected(course); expanded = false }) }
        }
    }
}

@Composable fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(message, color = SecondaryLight, fontSize = 14.sp)
    }
}
