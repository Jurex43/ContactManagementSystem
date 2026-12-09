package com.example.contactmanagementsystem;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ContactValidatorTest {

    @Test
    public void validContactFieldsAreAccepted() {
        assertTrue(ContactValidator.isValidName("Jane Dela Cruz"));
        assertTrue(ContactValidator.isValidPhone("+63 917 123 4567"));
        assertTrue(ContactValidator.isValidEmail("jane@example.com"));
    }

    @Test
    public void blankFieldsAreRejected() {
        assertFalse(ContactValidator.isValidName("   "));
        assertFalse(ContactValidator.isValidPhone(""));
        assertFalse(ContactValidator.isValidEmail(" "));
    }

    @Test
    public void phoneNeedsSevenToFifteenDigits() {
        assertFalse(ContactValidator.isValidPhone("123456"));
        assertFalse(ContactValidator.isValidPhone("1234567890123456"));
        assertFalse(ContactValidator.isValidPhone("call me"));
        assertTrue(ContactValidator.isValidPhone("(02) 8888-777"));
    }

    @Test
    public void malformedEmailsAreRejected() {
        assertFalse(ContactValidator.isValidEmail("jane.example.com"));
        assertFalse(ContactValidator.isValidEmail("jane@example"));
        assertFalse(ContactValidator.isValidEmail("jane @example.com"));
        assertTrue(ContactValidator.isValidEmail("jane+contacts@example.co.uk"));
    }
}
