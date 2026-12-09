package com.example.contactmanagementsystem;

import android.content.Context;
import android.content.Intent;

/** Central place for the explicit Intents used to navigate between screens. */
public final class ContactIntents {

    public static final String EXTRA_CONTACT_ID =
            "com.example.contactmanagementsystem.extra.CONTACT_ID";

    private ContactIntents() {
    }

    public static Intent addContact(Context context) {
        return new Intent(context, AddContactActivity.class);
    }

    public static Intent viewContact(Context context, long contactId) {
        return new Intent(context, ContactDetailActivity.class)
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }

    public static Intent editContact(Context context, long contactId) {
        return new Intent(context, EditContactActivity.class)
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }
}
