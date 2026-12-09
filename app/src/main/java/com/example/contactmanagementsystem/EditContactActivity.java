package com.example.contactmanagementsystem;

// Bundle nag-carry sa saved state into onCreate.
import android.os.Bundle;
// Toast para sa error ug success messages.
import android.widget.Toast;

/** Separate screen para mag-update og existing contact. */
public class EditContactActivity extends ContactFormActivity {

    // Database helper para i-load ug i-update ang contact.
    private ContactDbHelper dbHelper;
    // ID sa contact nga gi-edit, o -1 kung wala.
    private long contactId = -1L;

    // I-load ang existing contact sa shared form.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Pahibaw-a ang shared form screen nga i-build ang layout ug views.
        super.onCreate(savedInstanceState);
        // Maghimo sa helper nga mag-read ug mag-write sa contacts table.
        dbHelper = new ContactDbHelper(this);

        // Kuhaa ang contact ID nga gi-pass sa calling screen.
        contactId = getIntent().getLongExtra(ContactIntents.EXTRA_CONTACT_ID, -1L);
        // Pangitaa ang contact nga dapat i-edit.
        Contact contact = dbHelper.getContactById(contactId);

        // Handle kung missing o deleted na ang contact.
        if (contact == null) {
            // Sultihi ang user nga wala na ang contact.
            Toast.makeText(this, R.string.contact_not_found, Toast.LENGTH_SHORT).show();
            // Sirhi ang empty screen.
            finish();
            // Hunonga ang loading.
            return;
        }

        // Fill ang fields sa current values sa contact.
        populateForm(contact);
        // Ipakita ang contact ID sa toolbar title.
        setFormTitle(getString(R.string.edit_contact_with_id, contact.getId()));
    }

    // Mag-supply sa fallback toolbar title para sa edit screen.
    @Override
    protected int getFormTitle() {
        // Gamita ang "Edit contact" string resource.
        return R.string.edit_contact;
    }

    // I-save ang validated form values balik sa database.
    @Override
    protected void saveContact(String fullName, String phone, String email) {
        // Maghimo og contact object uban sa existing ID ug bag-ong values.
        Contact updated = new Contact(contactId, fullName, phone, email);

        // Hunonga kung wala ni-update ang database og row.
        if (!dbHelper.updateContact(updated)) {
            // Ipakita ang generic save-failure message.
            showFormError(R.string.save_failed);
            // Ibilin ang form open para makaretry ang user.
            return;
        }

        // Confirm nga na-update ang contact.
        Toast.makeText(this, R.string.contact_updated, Toast.LENGTH_SHORT).show();
        // Sirhi ang form ug mobalik sa previous screen.
        finish();
    }

    // I-release ang database helper kung ma-destroy ang screen.
    @Override
    protected void onDestroy() {
        // I-close ang database connection.
        dbHelper.close();
        // Pahibaw-a ang parent class nga humanon ang cleanup.
        super.onDestroy();
    }
}
