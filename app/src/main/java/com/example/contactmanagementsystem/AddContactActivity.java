package com.example.contactmanagementsystem;

// Bundle ang saved-state container nga gipasa sa onCreate.
import android.os.Bundle;
// Toast para sa confirmation o error message.
import android.widget.Toast;

/** Separate screen para mag-create og bag-ong contact. */
public class AddContactActivity extends ContactFormActivity {

    // Database helper para i-insert ang bag-ong contact.
    private ContactDbHelper dbHelper;

    // I-set up ang screen nga gi-inherit gikan sa ContactFormActivity.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Pahibaw-a ang shared form screen nga i-build ang layout ug views.
        super.onCreate(savedInstanceState);
        // Maghimo sa helper nga mag-write sa contacts table.
        dbHelper = new ContactDbHelper(this);
    }

    // Mag-supply sa toolbar title para sa add screen.
    @Override
    protected int getFormTitle() {
        // Gamita ang "Add contact" string resource.
        return R.string.add_contact;
    }

    // I-save ang validated form values as a new database row.
    @Override
    protected void saveContact(String fullName, String phone, String email) {
        // I-insert ang contact ug kuhaa ang new row ID.
        long newId = dbHelper.insertContact(fullName, phone, email);

        // Kung -1 ang result, meaning wala na-insert sa SQLite.
        if (newId == -1) {
            // Ipakita ang generic save-failure message.
            showFormError(R.string.save_failed);
            // Hunonga before magpakita sa success message.
            return;
        }

        // Confirm nga na-save ang contact.
        Toast.makeText(this, R.string.contact_saved, Toast.LENGTH_SHORT).show();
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
