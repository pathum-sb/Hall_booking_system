package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.model.ReservationStatus
import com.example.hallbookingsystem.model.Schedule
import com.example.hallbookingsystem.model.User
import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.ui.components.PrimaryButton
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.viewmodel.ScheduleUiState
import com.example.hallbookingsystem.viewmodel.BookingUiState

private val DetailsDark = Color(0xFF242424)
private val DetailsCard = Color(0xFF3D3D3D)
private val Muted = Color(0xFFBDBDBD)

@Composable fun ReservationDetailsScreen(
    state: ScheduleUiState, currentUser: User?, bookingState: BookingUiState,
    onBack: () -> Unit, onCancelBooking: (User, Long) -> Unit,
    onConsumeCancelSuccess: () -> Unit, onReloadSchedule: (Long) -> Unit, onRefreshSchedules: () -> Unit,
) {
    LaunchedEffect(bookingState.cancelSuccess, state.selectedSchedule?.id) {
        if (bookingState.cancelSuccess) {
            state.selectedSchedule?.let { onReloadSchedule(it.id) }
            onRefreshSchedules()
            onConsumeCancelSuccess()
        }
    }
    Column(Modifier.fillMaxSize().background(DetailsDark)) {
        Row(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = "Back" }, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("‹  Back") }
            Text("Reservation Details", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        when {
            state.isLoadingDetails -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryTeal) }
            state.scheduleNotFound -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Surface(color = DetailsCard, shape = RoundedCornerShape(16.dp)) { Text("Reservation not found", Modifier.padding(20.dp), color = Color.White, fontSize = 18.sp) }
                Spacer(Modifier.height(16.dp)); PrimaryButton("Go Back", onClick = onBack)
            }
            state.selectedSchedule != null -> DetailsContent(
                state.selectedSchedule,
                showCancel = currentUser?.role == UserRole.LECTURER && state.selectedSchedule.status != ReservationStatus.CANCELLED,
                isCancelling = bookingState.isCancelling,
                errorMessage = bookingState.errorMessage,
                onCancel = { user, id -> onCancelBooking(user, id) },
                currentUser = currentUser,
            )
        }
    }
}

@Composable private fun DetailsContent(schedule: Schedule, showCancel: Boolean, isCancelling: Boolean, errorMessage: String?, currentUser: User?, onCancel: (User, Long) -> Unit) {
    var showConfirmation by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(Modifier.fillMaxWidth(), color = DetailsCard, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(schedule.subject, Modifier.weight(1f), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    val statusColor = when (schedule.status) { ReservationStatus.CONFIRMED -> Color(0xFF2E7D32); ReservationStatus.PENDING -> Color(0xFFF57C00); ReservationStatus.CANCELLED -> Color(0xFFD32F2F) }
                    Surface(color = statusColor, shape = RoundedCornerShape(50)) { Text(schedule.status.name, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                }
                Surface(color = PrimaryTeal, shape = RoundedCornerShape(50)) { Text(schedule.type.name, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = Color.White, fontSize = 12.sp) }
                DetailRow("Course", schedule.course)
                DetailRow("Lecturer", schedule.lecturer)
                DetailRow("Date", DateTimeUtils.parseDate(schedule.date).format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.US)))
                DetailRow("Starting Time", DateTimeUtils.parseTime(schedule.startTime).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US)))
                DetailRow("Ending Time", DateTimeUtils.parseTime(schedule.endTime).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US)))
                DetailRow("Hall/Laboratory", schedule.hall)
                DetailRow("Academic Year", DateTimeUtils.formatAcademicYear(schedule.academicYear))
                DetailRow("Description", schedule.description?.takeIf { it.isNotBlank() } ?: "No additional description provided.")
            }
        }
        errorMessage?.let { Text(it, color = Color(0xFFD32F2F)) }
        if (showCancel && currentUser != null) {
            Button(onClick = { showConfirmation = true }, enabled = !isCancelling, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) {
                Text(if (isCancelling) "Cancelling…" else "Cancel Booking", color = Color.White)
            }
        }
    }
    if (showConfirmation && currentUser != null) AlertDialog(
        onDismissRequest = { showConfirmation = false },
        title = { Text("Cancel this reservation?") },
        text = { Text("Cancelling releases the hall and time slot for other bookings.") },
        confirmButton = { TextButton(onClick = { showConfirmation = false; onCancel(currentUser, schedule.id) }) { Text("Cancel Booking", color = Color(0xFFD32F2F)) } },
        dismissButton = { TextButton(onClick = { showConfirmation = false }) { Text("Keep Booking") } },
    )
}

@Composable private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 16.sp)
    }
}
