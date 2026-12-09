package com.example.contactmanagementsystem;

// Context ang kinahanglan para makahimo og Intent.
import android.content.Context;
// Intent nag-describe kung asa nga activity ang ablihan.
import android.content.Intent;

/** Central place para sa explicit Intents nga gigamit sa navigation between screens. */
public final class ContactIntents {

    // Key nga gigamit para mo-pass og contact ID between screens.
    public static final String EXTRA_CONTACT_ID =
            "com.example.contactmanagementsystem.extra.CONTACT_ID";

    // Private constructor para dili makahimo og instance niini nga helper class.
    private ContactIntents() {
    }

    // Maghimo og Intent nga mo-open sa add-contact screen.
    public static Intent addContact(Context context) {
        return new Intent(context, AddContactActivity.class);
    }

    // Maghimo og Intent nga mo-open sa detail screen para sa usa ka contact.
    public static Intent viewContact(Context context, long contactId) {
        return new Intent(context, ContactDetailActivity.class)
                // I-pass ang contact ID isip extra.
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }

    // Maghimo og Intent nga mo-open sa edit screen para sa usa ka contact.
    public static Intent editContact(Context context, long contactId) {
        return new Intent(context, EditContactActivity.class)
                // I-pass ang contact ID isip extra.
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }
}
