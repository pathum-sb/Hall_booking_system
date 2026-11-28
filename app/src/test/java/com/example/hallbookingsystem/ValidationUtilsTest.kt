package com.example.hallbookingsystem

import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.util.ValidationUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {
    @Test fun validLoginPasses() {
        assertTrue(ValidationUtils.validateLogin("  ICT23001  ", "password").isValid)
    }

    @Test fun emptyLoginUserIdFails() {
        assertFalse(ValidationUtils.validateLogin("", "password").isValid)
    }

    @Test fun whitespaceLoginUserIdFails() {
        assertFalse(ValidationUtils.validateLogin(" \t\n ", "password").isValid)
    }

    @Test fun emptyLoginPasswordFails() {
        assertFalse(ValidationUtils.validateLogin("ICT23001", "").isValid)
    }

    @Test fun emptyRegistrationNameFails() {
        assertFalse(registration(name = "").isValid)
    }

    @Test fun whitespaceRegistrationNameFails() {
        assertFalse(registration(name = "  \t ").isValid)
    }

    @Test fun emptyRegistrationUserIdFails() {
        assertFalse(registration(userId = "").isValid)
    }

    @Test fun whitespaceRegistrationUserIdFails() {
        assertFalse(registration(userId = " \n ").isValid)
    }

    @Test fun passwordShorterThanEightCharactersFails() {
        assertFalse(registration(password = "1234567", confirmPassword = "1234567").isValid)
    }

    @Test fun exactlyEightCharacterPasswordPasses() {
        assertTrue(registration(password = "12345678", confirmPassword = "12345678").isValid)
    }

    @Test fun longerPasswordPasses() {
        assertTrue(registration(password = "a-longer-password", confirmPassword = "a-longer-password").isValid)
    }

    @Test fun matchingPasswordAndConfirmationPass() {
        assertTrue(registration().isValid)
    }

    @Test fun mismatchedPasswordAndConfirmationFails() {
        assertFalse(registration(confirmPassword = "DifferentPass1").isValid)
    }

    @Test fun completeValidRegistrationPasses() {
        assertTrue(ValidationUtils.validateRegistration("Ayesha Perera", "ICT23001", "Student@123", "Student@123", UserRole.STUDENT).isValid)
    }

    @Test fun completeInvalidRegistrationHasClearError() {
        val result = ValidationUtils.validateRegistration(" ", " ", "short", "different", null)
        assertFalse(result.isValid)
        assertTrue(result.errors.isNotEmpty())
        assertTrue(result.errors.all { it.isNotBlank() })
    }

    private fun registration(
        name: String = "Ayesha Perera",
        userId: String = "ICT23001",
        password: String = "Student@123",
        confirmPassword: String = password,
    ) = ValidationUtils.validateRegistration(name, userId, password, confirmPassword, UserRole.STUDENT)
}
