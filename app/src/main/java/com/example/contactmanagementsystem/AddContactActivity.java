package com.example.contactmanagementsystem;

import android.os.Bundle;
import android.widget.Toast;

/** Separate screen for creating a new contact. */
public class AddContactActivity extends ContactFormActivity {

    private ContactDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new ContactDbHelper(this);
    }

    @Override
    protected int getFormTitle() {
        return R.string.add_contact;
    }

    @Override
    protected void saveContact(String fullName, String phone, String email) {
        long newId = dbHelper.insertContact(fullName, phone, email);

        if (newId == -1) {
            showFormError(R.string.save_failed);
            return;
        }

        Toast.makeText(this, R.string.contact_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
