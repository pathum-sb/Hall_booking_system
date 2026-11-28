package com.example.hallbookingsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hallbookingsystem.data.repository.ScheduleRepository
import com.example.hallbookingsystem.model.*
import com.example.hallbookingsystem.util.DateTimeUtils
import com.example.hallbookingsystem.util.doTimeRangesOverlap
import com.example.hallbookingsystem.util.validateBookingInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth

class BookingViewModel(private val scheduleRepository: ScheduleRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState = _uiState.asStateFlow()

    fun loadHalls() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { scheduleRepository.getAllHalls() }
                .onSuccess { halls -> _uiState.update { it.copy(halls = halls, isLoading = false) } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to load halls.") } }
        }
    }

    fun loadHallCalendar(hallId: Long, yearMonth: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val hall = scheduleRepository.getHallById(hallId) ?: error("Hall not found.")
                val month = yearMonth ?: _uiState.value.displayedYearMonth
                val availability = scheduleRepository.getHallMonthAvailability(hall.name, month)
                val selectedDate = _uiState.value.selectedDate.takeIf { it.startsWith(month) } ?: "$month-01"
                val active = scheduleRepository.getActiveSchedulesForHallAndDate(hall.name, selectedDate)
                Triple(hall, availability, selectedDate to active)
            }.onSuccess { (hall, availability, dateAndBookings) ->
                val (date, bookings) = dateAndBookings
                val slots = DateTimeUtils.STANDARD_TIME_SLOTS.map { (start, end) ->
                    val booking = bookings.firstOrNull { doTimeRangesOverlap(start, end, it.startTime, it.endTime) }
                    TimeSlot(start, end, booking == null, booking?.subject)
                }
                _uiState.update { it.copy(selectedHall = hall, displayedYearMonth = yearMonth ?: it.displayedYearMonth, monthAvailability = availability, selectedDate = date, hallTimeSlots = slots, isLoading = false) }
            }.onFailure { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to load hall availability.") } }
        }
    }

    fun changeCalendarMonth(monthOffset: Long) {
        val current = runCatching { YearMonth.parse(_uiState.value.displayedYearMonth) }.getOrElse { YearMonth.now() }
        val next = current.plusMonths(monthOffset)
        _uiState.update { it.copy(displayedYearMonth = next.toString()) }
        _uiState.value.selectedHall?.let { loadHallCalendar(it.id, next.toString()) }
    }

    fun selectCalendarDate(date: String) {
        val hall = _uiState.value.selectedHall ?: return
        viewModelScope.launch {
            runCatching { scheduleRepository.getActiveSchedulesForHallAndDate(hall.name, date) }
                .onSuccess { bookings ->
                    val slots = DateTimeUtils.STANDARD_TIME_SLOTS.map { (start, end) ->
                        val booking = bookings.firstOrNull { doTimeRangesOverlap(start, end, it.startTime, it.endTime) }
                        TimeSlot(start, end, booking == null, booking?.subject)
                    }
                    _uiState.update { it.copy(selectedDate = date, hallTimeSlots = slots, errorMessage = null) }
                }.onFailure { error -> _uiState.update { it.copy(errorMessage = error.message ?: "Unable to load availability.") } }
        }
    }

    fun searchAvailableHalls(date: String, startTime: String, endTime: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(searchDate = date, searchStartTime = startTime, searchEndTime = endTime, isLoading = true, hasSearched = true, errorMessage = null) }
            runCatching { scheduleRepository.searchAvailableHalls(date, startTime, endTime) }
                .onSuccess { halls -> _uiState.update { it.copy(availableHalls = halls, isLoading = false) } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to search halls.") } }
        }
    }

    fun submitBooking(user: User, hallId: Long, subject: String, course: String, date: String, startTime: String, endTime: String, academicYear: Int, type: SessionType, description: String?) {
        if (_uiState.value.isSubmitting || _uiState.value.isCancelling) return
        if (user.role != UserRole.LECTURER) { _uiState.update { it.copy(errorMessage = "Only lecturers can create hall bookings.") }; return }
        val errors = validateBookingInput(subject, course, date, startTime, endTime, academicYear, DateTimeUtils.todayIsoDate())
        if (errors.isNotEmpty()) { _uiState.update { it.copy(errorMessage = errors.first()) }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, bookingSuccessScheduleId = null) }
            val result = runCatching {
                val hall = scheduleRepository.getHallById(hallId) ?: error("Hall not found.")
                scheduleRepository.createBooking(hall.name, subject, course, user.name, user.id, date, startTime, endTime, academicYear, type, description)
                    .getOrThrow()
            }
            result.onSuccess { booking -> _uiState.update { it.copy(isSubmitting = false, bookingSuccessScheduleId = booking.id) } }
                .onFailure { error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = error.message ?: "Unable to create booking.") } }
        }
    }

    fun cancelBooking(user: User, scheduleId: Long) {
        if (_uiState.value.isSubmitting || _uiState.value.isCancelling) return
        if (user.role != UserRole.LECTURER) { _uiState.update { it.copy(errorMessage = "Only lecturers can cancel hall bookings.") }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, errorMessage = null, cancelSuccess = false) }
            scheduleRepository.cancelBooking(scheduleId)
                .onSuccess { _uiState.update { it.copy(isCancelling = false, cancelSuccess = true) } }
                .onFailure { error -> _uiState.update { it.copy(isCancelling = false, errorMessage = error.message ?: "Unable to cancel booking.") } }
        }
    }

    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }
    fun consumeBookingSuccess() { _uiState.update { it.copy(bookingSuccessScheduleId = null) } }
    fun consumeCancelSuccess() { _uiState.update { it.copy(cancelSuccess = false) } }
}
