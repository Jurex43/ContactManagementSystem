package com.example.contactmanagementsystem;

// assertFalse nag-check kung false ang condition.
import static org.junit.Assert.assertFalse;
// assertTrue nag-check kung true ang condition.
import static org.junit.Assert.assertTrue;

// Test nag-mark sa method isip JUnit test case.
import org.junit.Test;

// Unit tests para sa shared contact validation rules.
public class ContactValidatorTest {

    // Valid names, phone numbers, ug emails dapat ma-accept.
    @Test
    public void validContactFieldsAreAccepted() {
        // Valid ang normal full name.
        assertTrue(ContactValidator.isValidName("Jane Dela Cruz"));
        // Valid ang phone number nga naay punctuation ug spaces.
        assertTrue(ContactValidator.isValidPhone("+63 917 123 4567"));
        // Valid ang normal email address.
        assertTrue(ContactValidator.isValidEmail("jane@example.com"));
    }

    // Dapat i-reject ang blank values.
    @Test
    public void blankFieldsAreRejected() {
        // Spaces lang kay dili name.
        assertFalse(ContactValidator.isValidName("   "));
        // Invalid ang empty phone number.
        assertFalse(ContactValidator.isValidPhone(""));
        // Dili valid email ang single space.
        assertFalse(ContactValidator.isValidEmail(" "));
    }

    // Dapat 7 hangtod 15 digits ang phone number.
    @Test
    public void phoneNeedsSevenToFifteenDigits() {
        // Mubo ra ang six digits.
        assertFalse(ContactValidator.isValidPhone("123456"));
        // Sobra ka taas ang sixteen digits.
        assertFalse(ContactValidator.isValidPhone("1234567890123456"));
        // Dili pwede ang letters.
        assertFalse(ContactValidator.isValidPhone("call me"));
        // Valid ang formatted landline nga naay 9 digits.
        assertTrue(ContactValidator.isValidPhone("(02) 8888-777"));
    }

    // Dapat i-reject ang malformed email addresses.
    @Test
    public void malformedEmailsAreRejected() {
        // Wala'y @ sign.
        assertFalse(ContactValidator.isValidEmail("jane.example.com"));
        // Wala'y dot ug top-level domain ang domain.
        assertFalse(ContactValidator.isValidEmail("jane@example"));
        // Dili pwede ang spaces sa email address.
        assertFalse(ContactValidator.isValidEmail("jane @example.com"));
        // Valid ang plus tag ug multi-part domain.
        assertTrue(ContactValidator.isValidEmail("jane+contacts@example.co.uk"));
    }
}
