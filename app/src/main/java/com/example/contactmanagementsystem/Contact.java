package com.example.contactmanagementsystem;

import java.util.Locale;

/** A single contact stored in the local SQLite database. */
public class Contact {

    private final long id;
    private final String fullName;
    private final String phone;
    private final String email;

    public Contact(long id, String fullName, String phone, String email) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    /** Returns up to two letters used for the contact's avatar. */
    public String getInitials() {
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();

        for (String part : parts) {
            if (!part.isEmpty() && initials.length() < 2) {
                initials.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            }
        }

        return initials.length() == 0 ? "?" : initials.toString();
    }
}
