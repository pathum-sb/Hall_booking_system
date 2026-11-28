package com.example.hallbookingsystem

import com.example.hallbookingsystem.util.PasswordUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class PasswordUtilsTest {
    @Test fun generatedSaltIsNonEmptyValidBase64() {
        val salt = PasswordUtils.createHash("correct horse battery staple").salt
        assertTrue(salt.isNotEmpty())
        assertTrue(Base64.getDecoder().decode(salt).isNotEmpty())
    }

    @Test fun generatedHashIsNonEmptyValidBase64() {
        val hash = PasswordUtils.createHash("correct horse battery staple").hash
        assertTrue(hash.isNotEmpty())
        assertTrue(Base64.getDecoder().decode(hash).isNotEmpty())
    }

    @Test fun correctPasswordVerifies() {
        val credentials = PasswordUtils.createHash("Lecturer@123")
        assertTrue(PasswordUtils.verify("Lecturer@123", credentials.hash, credentials.salt))
    }

    @Test fun incorrectPasswordDoesNotVerify() {
        val credentials = PasswordUtils.createHash("Lecturer@123")
        assertFalse(PasswordUtils.verify("Student@123", credentials.hash, credentials.salt))
    }

    @Test fun samePasswordGetsDifferentHashesWithGeneratedSalts() {
        val first = PasswordUtils.createHash("same password")
        val second = PasswordUtils.createHash("same password")
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
    }

    @Test fun passwordVerificationIsCaseSensitive() {
        val credentials = PasswordUtils.createHash("CaseSensitive")
        assertFalse(PasswordUtils.verify("casesensitive", credentials.hash, credentials.salt))
    }

    @Test fun passwordVerificationDoesNotTrimSpaces() {
        val credentials = PasswordUtils.createHash(" password ")
        assertFalse(PasswordUtils.verify("password", credentials.hash, credentials.salt))
        assertFalse(PasswordUtils.verify("password ", credentials.hash, credentials.salt))
        assertTrue(PasswordUtils.verify(" password ", credentials.hash, credentials.salt))
    }
}
