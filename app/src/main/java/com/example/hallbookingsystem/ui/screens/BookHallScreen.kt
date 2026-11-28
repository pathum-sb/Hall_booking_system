package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.hallbookingsystem.model.Hall
import com.example.hallbookingsystem.ui.components.*
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.viewmodel.BookingUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun BookHallScreen(
    state: BookingUiState,
    onLoadHalls: () -> Unit,
    onSearch: (String, String, String) -> Unit,
    onBrowseHall: (Long) -> Unit,
    onSearchHall: (Long, String, String, String) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchDate by rememberSaveable { mutableStateOf(DateTimeUtils.todayIsoDate()) }
    var startTime by rememberSaveable { mutableStateOf("08:00") }
    var endTime by rememberSaveable { mutableStateOf("10:00") }
    LaunchedEffect(Unit) { onLoadHalls() }
    Column(Modifier.fillMaxSize().background(Color(0xFF242424))) {
        Column(Modifier.fillMaxWidth().background(PrimaryTeal).statusBarsPadding()) {
            Text("Book Hall", Modifier.padding(start = 20.dp, top = 18.dp, bottom = 10.dp), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PrimaryTeal,
                contentColor = Color.White,
                indicator = { positions ->
                    Box(
                        Modifier.fillMaxWidth()
                            .wrapContentSize(Alignment.BottomStart)
                            .offset(x = positions[selectedTab].left)
                            .width(positions[selectedTab].width)
                            .height(3.dp)
                            .background(Color.White),
                    )
                },
            ) {
                Tab(selectedTab == 0, { selectedTab = 0 }, selectedContentColor = Color.White, unselectedContentColor = Color.White.copy(alpha = .72f), text = { Text("Browse Halls", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) })
                Tab(selectedTab == 1, { selectedTab = 1 }, selectedContentColor = Color.White, unselectedContentColor = Color.White.copy(alpha = .72f), text = { Text("Search by Date & Time", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) })
            }
        }
        Box(Modifier.fillMaxSize().weight(1f).background(Color(0xFF242424), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))) {
            if (selectedTab == 0) {
                when {
                    state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = PrimaryTeal)
                    state.halls.isEmpty() -> EmptyState("No halls found", "The hall directory is empty.")
                    else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.halls, key = { it.id }) { hall -> HallCard(hall) { onBrowseHall(hall.id) } }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Find an available hall", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                                Text("Choose a date and the time you need.", color = Color(0xFFBDBDBD), fontSize = 14.sp)
                            }
                            DateSelector(searchDate, { searchDate = it })
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TimeSelector("Start Time", startTime, 8 * 60, 16 * 60 + 30, { startTime = it }, Modifier.weight(1f))
                                TimeSelector("End Time", endTime, 8 * 60 + 30, 17 * 60, { endTime = it }, Modifier.weight(1f))
                            }
                            val validRange = startTime < endTime
                            if (!validRange) Text("End time must be after start time.", color = Color(0xFFD32F2F))
                            PrimaryButton("Search Available Halls", enabled = validRange && !state.isLoading) { onSearch(searchDate, startTime, endTime) }
                        }
                    }
                    state.errorMessage?.let { Text(it, color = Color(0xFFD32F2F)) }
                    if (state.isLoading) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = PrimaryTeal)
                    else if (state.hasSearched) {
                        if (state.availableHalls.isEmpty()) EmptyState("No halls available", "Try another date or time range.")
                        else state.availableHalls.forEach { hall -> HallCard(hall) { onSearchHall(hall.id, searchDate, startTime, endTime) } }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun DateSelector(value: String, onSelect: (String) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Date", color = Color(0xFFBDBDBD), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(6.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF111111))) {
            Text(displayDate(value), Modifier.weight(1f))
            Text("▾", color = Color(0xFF555555))
        }
    }
    if (showPicker) {
        val initialDate = runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !LocalDate.ofInstant(java.time.Instant.ofEpochMilli(utcTimeMillis), ZoneOffset.UTC).isBefore(LocalDate.now())
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = { TextButton(onClick = {
                pickerState.selectedDateMillis?.let { millis -> onSelect(LocalDate.ofInstant(java.time.Instant.ofEpochMilli(millis), ZoneOffset.UTC).toString()) }
                showPicker = false
            }) { Text("Select", color = PrimaryTeal) } },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun TimeSelector(label: String, value: String, minimumMinute: Int, maximumMinute: Int, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var showPicker by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Color(0xFFBDBDBD), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(6.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF111111))) {
            Text(displayTime(value), Modifier.weight(1f))
            Text("◷", color = Color(0xFF555555), fontSize = 18.sp)
        }
    }
    if (showPicker) {
        val initial = runCatching { LocalTime.parse(value) }.getOrDefault(LocalTime.of(minimumMinute / 60, minimumMinute % 60))
        val pickerState = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Select $label") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${displayTime("%02d:%02d".format(minimumMinute / 60, minimumMinute % 60))} – ${displayTime("%02d:%02d".format(maximumMinute / 60, maximumMinute % 60))}", color = Color(0xFF555555))
                    TimePicker(pickerState)
                }
            },
            confirmButton = { TextButton(onClick = {
                val minuteOfDay = pickerState.hour * 60 + pickerState.minute
                if (minuteOfDay in minimumMinute..maximumMinute) {
                    onSelect("%02d:%02d".format(pickerState.hour, pickerState.minute))
                    showPicker = false
                }
            }, enabled = pickerState.hour * 60 + pickerState.minute in minimumMinute..maximumMinute) { Text("Select", color = PrimaryTeal) } },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } },
        )
    }
}

private fun displayDate(iso: String): String = runCatching { LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US)) }.getOrDefault(iso)
private fun displayTime(value: String): String = runCatching { LocalTime.parse(value).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)) }.getOrDefault(value)
