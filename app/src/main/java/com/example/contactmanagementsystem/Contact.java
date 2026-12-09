package com.example.contactmanagementsystem;

// Locale para language-independent ang uppercase conversion.
import java.util.Locale;

/** Usa ka contact nga gi-store sa local SQLite database. */
public class Contact {

    // Unique row ID nga gi-assign sa SQLite.
    private final long id;
    // Full name sa contact.
    private final String fullName;
    // Phone number sa contact.
    private final String phone;
    // Email address sa contact.
    private final String email;

    // Maghimo og immutable contact uban sa tanan fields.
    public Contact(long id, String fullName, String phone, String email) {
        // I-store ang database row ID.
        this.id = id;
        // I-store ang full name.
        this.fullName = fullName;
        // I-store ang phone number.
        this.phone = phone;
        // I-store ang email address.
        this.email = email;
    }

    // I-return ang database row ID.
    public long getId() {
        return id;
    }

    // I-return ang full name.
    public String getFullName() {
        return fullName;
    }

    // I-return ang phone number.
    public String getPhone() {
        return phone;
    }

    // I-return ang email address.
    public String getEmail() {
        return email;
    }

    /** Mag-return og hangtod duha ka letters para sa contact's avatar. */
    public String getInitials() {
        // Split ang name sa bisan unsang whitespace.
        String[] parts = fullName.trim().split("\\s+");
        // I-build ang initials letter by letter.
        StringBuilder initials = new StringBuilder();

        // Libota ang matag word sa name.
        for (String part : parts) {
            // Mag-add og letter samtang wala pa moabot og duha.
            if (!part.isEmpty() && initials.length() < 2) {
                // Kuhaa ang first letter ug himoa nga uppercase.
                initials.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            }
        }

        // Fallback sa "?" kung walay usable letters ang name.
        return initials.length() == 0 ? "?" : initials.toString();
    }
}
