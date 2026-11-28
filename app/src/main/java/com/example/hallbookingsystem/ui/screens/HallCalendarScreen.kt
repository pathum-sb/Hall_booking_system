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
import com.example.hallbookingsystem.model.DateAvailability
import com.example.hallbookingsystem.model.Hall
import com.example.hallbookingsystem.ui.components.PrimaryButton
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.viewmodel.BookingUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CalendarGreen = Color(0xFF2E7D32)
private val CalendarAmber = Color(0xFFF57C00)
private val CalendarRed = Color(0xFFD32F2F)

@Composable fun HallCalendarScreen(hallId: Long, state: BookingUiState, onBack: () -> Unit, onLoad: (Long, String?) -> Unit, onChangeMonth: (Long) -> Unit, onSelectDate: (String) -> Unit, onContinue: (Long, String, String, String) -> Unit) {
    val hall = state.selectedHall
    LaunchedEffect(hallId) { onLoad(hallId, null) }
    var selectedStart by rememberSaveable { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Color(0xFF242424))) {
        Row(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("‹  Back") }
            Text(hall?.name ?: "Hall Availability", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        if (state.isLoading && hall == null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryTeal) }
        else Column(Modifier.fillMaxSize().weight(1f).verticalScroll(rememberScrollState()).imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.errorMessage?.let { Text(it, color = CalendarRed) }
            hall?.let { HallSummary(it) }
            CalendarGrid(state, onChangeMonth, onSelectDate, onSelectedChanged = { selectedStart = null })
            Text("Time Slots", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            state.hallTimeSlots.forEach { slot ->
                val selected = slot.isAvailable && selectedStart == slot.startTime
                Surface(onClick = { if (slot.isAvailable) selectedStart = slot.startTime }, enabled = slot.isAvailable, color = when { selected -> PrimaryTeal; slot.isAvailable -> Color(0xFF3D3D3D); else -> Color(0xFF303030) }, shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${slot.startTime} – ${slot.endTime}", color = if (slot.isAvailable || selected) Color.White else Color(0xFFBDBDBD), fontWeight = FontWeight.SemiBold)
                            if (!slot.isAvailable) Text(slot.bookedSubject?.let { "Booked · $it" } ?: "Booked", color = Color(0xFFBDBDBD), fontSize = 13.sp)
                        }
                        Text(if (slot.isAvailable) "Available" else "Booked", color = if (slot.isAvailable) Color(0xFF81C784) else Color(0xFFBDBDBD), fontSize = 13.sp)
                    }
                }
            }
            val chosen = state.hallTimeSlots.firstOrNull { it.startTime == selectedStart && it.isAvailable }
            PrimaryButton("Continue to Booking Details", enabled = chosen != null && hall != null) {
                if (hall != null && chosen != null) onContinue(hall.id, state.selectedDate, chosen.startTime, chosen.endTime)
            }
        }
    }
}

@Composable private fun HallSummary(hall: Hall) {
    Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(hall.building, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(if (hall.type.name == "LECTURE") "Lecture Hall" else "Lab", color = Color(0xFFBDBDBD))
            Text(if (hall.hasAc) "AC Available" else "Non-AC", color = if (hall.hasAc) Color(0xFF81C784) else Color(0xFFBDBDBD))
            Text("Capacity: ${hall.capacity} students", color = Color(0xFFBDBDBD))
        }
    }
}

@Composable private fun CalendarGrid(state: BookingUiState, onChangeMonth: (Long) -> Unit, onSelectDate: (String) -> Unit, onSelectedChanged: () -> Unit) {
    val month = remember(state.displayedYearMonth) { runCatching { YearMonth.parse(state.displayedYearMonth) }.getOrElse { YearMonth.now() } }
    Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onChangeMonth(-1) }) { Text("‹", color = Color.White, fontSize = 24.sp) }
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)), color = Color.White, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { onChangeMonth(1) }) { Text("›", color = Color.White, fontSize = 24.sp) }
            }
            Row(Modifier.fillMaxWidth()) { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { Text(it, Modifier.weight(1f), color = Color(0xFFBDBDBD), fontSize = 12.sp) } }
            val cells: List<LocalDate?> = List(month.atDay(1).dayOfWeek.value - 1) { null } + (1..month.lengthOfMonth()).map(month::atDay)
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        Box(Modifier.weight(1f).height(42.dp), contentAlignment = Alignment.Center) {
                            if (date != null) {
                                val iso = date.toString()
                                val past = date.isBefore(LocalDate.now())
                                val availability = state.monthAvailability[iso] ?: DateAvailability.AVAILABLE
                                val enabled = !past && availability != DateAvailability.FULLY_BOOKED
                                val color = when (availability) { DateAvailability.AVAILABLE -> CalendarGreen; DateAvailability.PARTIALLY_BOOKED -> CalendarAmber; DateAvailability.FULLY_BOOKED -> CalendarRed }
                                val selected = iso == state.selectedDate
                                FilledTonalButton(onClick = { onSelectedChanged(); onSelectDate(iso) }, enabled = enabled, modifier = Modifier.size(36.dp), contentPadding = PaddingValues(0.dp), shape = RoundedCornerShape(50), colors = ButtonDefaults.filledTonalButtonColors(containerColor = if (selected) PrimaryTeal else color, contentColor = Color.White, disabledContainerColor = Color.Transparent, disabledContentColor = Color(0xFF757575))) { Text(date.dayOfMonth.toString(), fontSize = 12.sp) }
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Legend(CalendarGreen, "Available"); Legend(CalendarAmber, "Partially Booked"); Legend(CalendarRed, "Fully Booked")
            }
        }
    }
}

@Composable private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(Modifier.size(8.dp), color = color, shape = RoundedCornerShape(50)) {}
        Text(label, color = Color(0xFFBDBDBD), fontSize = 9.sp)
    }
}
