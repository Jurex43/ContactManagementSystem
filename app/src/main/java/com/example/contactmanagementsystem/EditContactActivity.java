package com.example.contactmanagementsystem;

import android.os.Bundle;
import android.widget.Toast;

/** Separate screen for updating an existing contact. */
public class EditContactActivity extends ContactFormActivity {

    private ContactDbHelper dbHelper;
    private long contactId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new ContactDbHelper(this);

        contactId = getIntent().getLongExtra(ContactIntents.EXTRA_CONTACT_ID, -1L);
        Contact contact = dbHelper.getContactById(contactId);

        if (contact == null) {
            Toast.makeText(this, R.string.contact_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateForm(contact);
        setFormTitle(getString(R.string.edit_contact_with_id, contact.getId()));
    }

    @Override
    protected int getFormTitle() {
        return R.string.edit_contact;
    }

    @Override
    protected void saveContact(String fullName, String phone, String email) {
        Contact updated = new Contact(contactId, fullName, phone, email);

        if (!dbHelper.updateContact(updated)) {
            showFormError(R.string.save_failed);
            return;
        }

        Toast.makeText(this, R.string.contact_updated, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
