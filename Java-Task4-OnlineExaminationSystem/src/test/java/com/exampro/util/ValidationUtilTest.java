package com.exampro.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void emailValidation() {
        assertTrue(ValidationUtil.isValidEmail("student@exampro.com"));
        assertTrue(ValidationUtil.isValidEmail("john.doe+1@university.edu.in"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("user@domain"));
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    void usernameValidation() {
        assertTrue(ValidationUtil.isValidUsername("aarav_01"));
        assertTrue(ValidationUtil.isValidUsername("john.doe"));
        assertFalse(ValidationUtil.isValidUsername("ab"));
        assertFalse(ValidationUtil.isValidUsername("user name"));
        assertFalse(ValidationUtil.isValidUsername("user@name"));
    }

    @Test
    void passwordStrengthValidation() {
        assertNotNull(ValidationUtil.validatePasswordStrength("Short1!"));
        assertNotNull(ValidationUtil.validatePasswordStrength("lowercase1!"));
        assertNotNull(ValidationUtil.validatePasswordStrength("UPPERCASE1!"));
        assertNotNull(ValidationUtil.validatePasswordStrength("NoDigitsHere!"));
        assertNotNull(ValidationUtil.validatePasswordStrength("NoSpecial123"));
        assertNull(ValidationUtil.validatePasswordStrength("StrongPass@1"));
    }

    @Test
    void phoneValidation_optionalAndFormatChecked() {
        assertTrue(ValidationUtil.isValidPhone(null));
        assertTrue(ValidationUtil.isValidPhone(""));
        assertTrue(ValidationUtil.isValidPhone("+91 98765-43210"));
        assertFalse(ValidationUtil.isValidPhone("abc123"));
    }
}
