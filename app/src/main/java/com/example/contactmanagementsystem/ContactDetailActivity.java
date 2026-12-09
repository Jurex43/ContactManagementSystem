package com.example.contactmanagementsystem;

// Bundle nag-carry sa saved state into onCreate.
import android.os.Bundle;
// View gigamit para sa root layout ug inset handling.
import android.view.View;
// TextView nag-display sa contact's details.
import android.widget.TextView;
// Toast nagpakita sa success ug error messages.
import android.widget.Toast;

// EdgeToEdge nag-draw sa screen luyo sa system bars.
import androidx.activity.EdgeToEdge;
// Nullable nag-document nga ang saved state pwede null.
import androidx.annotation.Nullable;
// AppCompatActivity ang base class sa screen.
import androidx.appcompat.app.AppCompatActivity;
// Insets nag-describe sa system bar sizes.
import androidx.core.graphics.Insets;
// ViewCompat nag-apply sa window-inset handling.
import androidx.core.view.ViewCompat;
// WindowInsetsCompat ang version-independent inset API.
import androidx.core.view.WindowInsetsCompat;

// MaterialToolbar ang top app bar.
import com.google.android.material.appbar.MaterialToolbar;
// MaterialButton gigamit para sa edit ug delete buttons.
import com.google.android.material.button.MaterialButton;
// MaterialAlertDialogBuilder naghimo sa delete confirmation dialog.
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Separate screen nga nagpakita sa usa ka contact uban sa edit ug delete actions. */
public class ContactDetailActivity extends AppCompatActivity {

    // Database helper para i-load ug i-delete ang contact.
    private ContactDbHelper dbHelper;
    // ID sa contact nga gi-display.
    private long contactId;
    // Ang loaded contact, o null kung wala makita.
    private Contact contact;

    // Nagpakita sa contact's initials.
    private TextView txtInitials;
    // Nagpakita sa contact's full name.
    private TextView txtName;
    // Nagpakita sa contact's database ID.
    private TextView txtContactId;
    // Nagpakita sa contact's phone number.
    private TextView txtPhone;
    // Nagpakita sa contact's email address.
    private TextView txtEmail;

    // Mag-build sa screen ug mag-wire sa mga button.
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Pahibaw-a ang parent activity nga i-restore ang saved state.
        super.onCreate(savedInstanceState);
        // Request og edge-to-edge layout.
        EdgeToEdge.enable(this);
        // I-load ang detail screen layout.
        setContentView(R.layout.activity_contact_detail);

        // Pangitaa ang root layout para sa inset handling.
        View root = findViewById(R.id.detailRoot);
        // Register sa window-inset listener.
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            // Basaha ang system bar sizes.
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // I-pad ang content palayo sa system bars.
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            // I-pass ang insets sa uban listeners.
            return insets;
        });

        // Pangitaa ang toolbar.
        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        // Himoa nga mo-close ang back arrow niini nga screen.
        toolbar.setNavigationOnClickListener(view -> finish());

        // Pangitaa ang initials label.
        txtInitials = findViewById(R.id.txtDetailInitials);
        // Pangitaa ang name label.
        txtName = findViewById(R.id.txtDetailName);
        // Pangitaa ang ID label.
        txtContactId = findViewById(R.id.txtDetailContactId);
        // Pangitaa ang phone label.
        txtPhone = findViewById(R.id.txtDetailPhone);
        // Pangitaa ang email label.
        txtEmail = findViewById(R.id.txtDetailEmail);

        // Maghimo sa database helper.
        dbHelper = new ContactDbHelper(this);
        // Basaha ang contact ID nga gi-pass sa calling screen.
        contactId = getIntent().getLongExtra(ContactIntents.EXTRA_CONTACT_ID, -1L);

        // Pangitaa ang edit button.
        MaterialButton editButton = findViewById(R.id.buttonEdit);
        // Ablihi ang edit screen kung i-tap ang button.
        editButton.setOnClickListener(view -> {
            // Navigate lang kung successfully na-load ang contact.
            if (contact != null) {
                startActivity(ContactIntents.editContact(this, contact.getId()));
            }
        });

        // Pangitaa ang delete button.
        MaterialButton deleteButton = findViewById(R.id.buttonDelete);
        // Mangayo og confirmation before deleting.
        deleteButton.setOnClickListener(view -> confirmDelete());
    }

    // I-reload ang contact kada makita balik ang screen.
    @Override
    protected void onResume() {
        // Pahibaw-a ang parent activity nga mo-resume normally.
        super.onResume();
        // I-load ang contact sa first open ug i-reload pagbalik gikan sa Edit.
        loadContact();
    }

    // Basaha ang contact gikan sa database ug filli ang views.
    private void loadContact() {
        // Pangitaa ang contact by ID.
        contact = dbHelper.getContactById(contactId);

        // Handle kung missing o deleted na ang contact.
        if (contact == null) {
            // Sultihi ang user nga wala na ang contact.
            Toast.makeText(this, R.string.contact_not_found, Toast.LENGTH_SHORT).show();
            // Sirhi ang empty screen.
            finish();
            // Hunonga ang loading.
            return;
        }

        // Ipakita ang initials.
        txtInitials.setText(contact.getInitials());
        // Ipakita ang full name.
        txtName.setText(contact.getFullName());
        // Ipakita ang database ID.
        txtContactId.setText(getString(R.string.contact_id_value, contact.getId()));
        // Ipakita ang phone number.
        txtPhone.setText(contact.getPhone());
        // Ipakita ang email address.
        txtEmail.setText(contact.getEmail());

        // I-describe ang initials para sa screen readers.
        txtInitials.setContentDescription(
                getString(R.string.initials_description, contact.getInitials()));
        // I-describe ang phone number para sa screen readers.
        txtPhone.setContentDescription(getString(R.string.phone_value, contact.getPhone()));
        // I-describe ang email address para sa screen readers.
        txtEmail.setContentDescription(getString(R.string.email_value, contact.getEmail()));
    }

    // Magpakita og confirmation dialog before deleting.
    private void confirmDelete() {
        // Wala'y buhaton kung walay loaded contact.
        if (contact == null) {
            return;
        }

        // I-build ug ipakita ang confirmation dialog.
        new MaterialAlertDialogBuilder(this)
                // I-set ang dialog title.
                .setTitle(R.string.delete_contact_title)
                // Pangutan-a kung dapat ba gyud i-delete ni nga contact.
                .setMessage(getString(R.string.delete_contact_message, contact.getFullName()))
                // Cancel kay mo-dismiss lang sa dialog.
                .setNegativeButton(R.string.cancel, null)
                // Confirm kay mo-perform sa deletion.
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteContact())
                // Ipakita ang dialog.
                .show();
    }

    // I-delete ang loaded contact ug sirhi ang screen kung successful.
    private void deleteContact() {
        // I-delete ang row ug check kung successful.
        if (dbHelper.deleteContact(contact.getId())) {
            // Confirm ang deletion.
            Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
            // Mobalik sa list.
            finish();
        } else {
            // Sultihi ang user nga failed ang deletion.
            Toast.makeText(this, R.string.delete_failed, Toast.LENGTH_SHORT).show();
        }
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
