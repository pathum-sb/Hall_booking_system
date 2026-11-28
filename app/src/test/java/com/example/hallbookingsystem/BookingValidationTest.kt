package com.example.hallbookingsystem

import com.example.hallbookingsystem.util.doTimeRangesOverlap
import com.example.hallbookingsystem.util.validateBookingInput
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingValidationTest {
    @Test fun overlappingTimeRangesConflict() {
        assertTrue(doTimeRangesOverlap("08:00", "10:00", "09:00", "11:00"))
    }

    @Test fun identicalTimeRangesConflict() {
        assertTrue(doTimeRangesOverlap("10:00", "12:00", "10:00", "12:00"))
    }

    @Test fun containedTimeRangeConflicts() {
        assertTrue(doTimeRangesOverlap("08:00", "12:00", "09:00", "10:00"))
    }

    @Test fun adjacentTimeRangesDoNotConflict() {
        assertFalse(doTimeRangesOverlap("10:00", "12:00", "12:00", "14:00"))
    }

    @Test fun disjointTimeRangesDoNotConflict() {
        assertFalse(doTimeRangesOverlap("08:00", "10:00", "13:00", "15:00"))
    }

    @Test fun validBookingForTodayPasses() {
        assertTrue(validateBookingInput("Lecture", "ICT", TODAY, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun validFutureBookingPasses() {
        assertTrue(validateBookingInput("Lecture", "ICT", FUTURE, "10:00", "12:00", 4, TODAY).isEmpty())
    }

    @Test fun emptySubjectFails() {
        assertFalse(validateBookingInput("", "ICT", TODAY, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun whitespaceSubjectFails() {
        assertFalse(validateBookingInput(" \t ", "ICT", TODAY, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun emptyCourseFails() {
        assertFalse(validateBookingInput("Lecture", "", TODAY, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun whitespaceCourseFails() {
        assertFalse(validateBookingInput("Lecture", "  ", TODAY, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun academicYearZeroFails() {
        assertFalse(validateBookingInput("Lecture", "ICT", TODAY, "08:00", "10:00", 0, TODAY).isEmpty())
    }

    @Test fun academicYearFiveFails() {
        assertFalse(validateBookingInput("Lecture", "ICT", TODAY, "08:00", "10:00", 5, TODAY).isEmpty())
    }

    @Test fun pastBookingDateFails() {
        assertFalse(validateBookingInput("Lecture", "ICT", PAST, "08:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun equalStartAndEndTimesFail() {
        assertFalse(validateBookingInput("Lecture", "ICT", TODAY, "10:00", "10:00", 1, TODAY).isEmpty())
    }

    @Test fun startTimeAfterEndTimeFails() {
        assertFalse(validateBookingInput("Lecture", "ICT", TODAY, "12:00", "10:00", 1, TODAY).isEmpty())
    }

    private companion object {
        const val TODAY = "2026-11-28"
        const val PAST = "2026-11-27"
        const val FUTURE = "2026-12-01"
    }
}
