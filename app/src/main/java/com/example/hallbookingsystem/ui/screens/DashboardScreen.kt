package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.ui.components.*
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.viewmodel.ScheduleUiState

private val DashboardDark = Color(0xFF242424)

@Composable fun DashboardScreen(state: ScheduleUiState, currentUserId: Long, onLoad: () -> Unit, onCourseSelected: (String) -> Unit, onCheck: (Long) -> Unit) {
    LaunchedEffect(Unit) { onLoad() }
    Column(Modifier.fillMaxSize().background(DashboardDark)) {
        Column(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Dashboard", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("TODAY'S SCHEDULE", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            CourseDropdown(state.courses, state.dashboardCourse, onCourseSelected)
        }
        Column(Modifier.fillMaxSize().weight(1f).background(DashboardDark, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).padding(top = 8.dp)) {
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryTeal) }
                state.todaySchedules.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState("No schedules found for today", if (state.dashboardCourse == "All Courses") "There are no reservations scheduled today." else "No ${state.dashboardCourse} schedules are scheduled today.")
                }
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.todaySchedules, key = { it.id }) { schedule -> ScheduleCard(schedule, onCheck, currentUserId) }
                }
            }
        }
    }
}
