package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import com.example.hallbookingsystem.ui.components.CourseDropdown
import com.example.hallbookingsystem.ui.components.EmptyState
import com.example.hallbookingsystem.ui.components.ScheduleCard
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.viewmodel.ScheduleUiState

@Composable fun ScheduleScreen(state: ScheduleUiState, currentUserId: Long, onLoad: () -> Unit, onCourseSelected: (String) -> Unit, onCheck: (Long) -> Unit) {
    LaunchedEffect(Unit) { onLoad() }
    Column(Modifier.fillMaxSize().background(Color(0xFF242424))) {
        Column(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("All Schedules", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            CourseDropdown(state.courses, state.allSchedulesCourse, onCourseSelected)
        }
        Box(Modifier.fillMaxSize().weight(1f).background(Color(0xFF242424), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = PrimaryTeal)
                state.allSchedules.isEmpty() -> EmptyState("No schedules found", if (state.allSchedulesCourse == "All Courses") "There are no reservations to display." else "No schedules found for ${state.allSchedulesCourse}.")
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.allSchedules, key = { it.id }) { schedule -> ScheduleCard(schedule, onCheck, currentUserId) }
                }
            }
        }
    }
}
