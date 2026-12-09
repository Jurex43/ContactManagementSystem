package com.example.contactmanagementsystem;

import java.util.regex.Pattern;

/** Validation rules shared by the contact form and unit tests. */
public final class ContactValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHARACTERS = Pattern.compile("[0-9+()\\-.\\s]+");

    private ContactValidator() {
    }

    public static boolean isValidName(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidPhone(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        String phone = value.trim();
        if (!PHONE_CHARACTERS.matcher(phone).matches()) {
            return false;
        }

        int digitCount = 0;
        for (int i = 0; i < phone.length(); i++) {
            if (Character.isDigit(phone.charAt(i))) {
                digitCount++;
            }
        }
        return digitCount >= 7 && digitCount <= 15;
    }

    public static boolean isValidEmail(String value) {
        return value != null && EMAIL_PATTERN.matcher(value.trim()).matches();
    }
}
