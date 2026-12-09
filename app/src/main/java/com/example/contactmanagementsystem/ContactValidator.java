package com.example.contactmanagementsystem;

// Pattern para ma-compile ang regular expressions nga gigamit sa validation.
import java.util.regex.Pattern;

/** Validation rules nga gi-share sa contact form ug unit tests. */
public final class ContactValidator {

    // Modawat og typical email address nga naay name, @, domain, ug TLD.
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    // Modawat lang og digits, spaces, ug common phone punctuation.
    private static final Pattern PHONE_CHARACTERS = Pattern.compile("[0-9+()\\-.\\s]+");

    // Private constructor para dili makahimo og instance niini nga utility class.
    private ContactValidator() {
    }

    // Valid ang name kung naay at least one non-space character.
    public static boolean isValidName(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Valid ang phone kung naay 7 hangtod 15 digits ug allowed characters.
    public static boolean isValidPhone(String value) {
        // Reject kung null o blank ang input.
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        // Tangtanga ang spaces sa kilid before checking.
        String phone = value.trim();
        // Reject ang letters ug uban pang unsupported characters.
        if (!PHONE_CHARACTERS.matcher(phone).matches()) {
            return false;
        }

        // Count sa digits sa phone number.
        int digitCount = 0;
        // Check ang matag character usa-usa.
        for (int i = 0; i < phone.length(); i++) {
            // Count lang ang numeric characters.
            if (Character.isDigit(phone.charAt(i))) {
                digitCount++;
            }
        }
        // Accept kung 7 hangtod 15 digits ang number.
        return digitCount >= 7 && digitCount <= 15;
    }

    // Valid ang email kung non-null ug mo-match sa email pattern.
    public static boolean isValidEmail(String value) {
        return value != null && EMAIL_PATTERN.matcher(value.trim()).matches();
    }
}
