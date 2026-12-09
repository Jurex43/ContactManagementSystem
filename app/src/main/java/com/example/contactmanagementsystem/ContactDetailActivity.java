package com.example.contactmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Separate screen that shows one contact with edit and delete actions. */
public class ContactDetailActivity extends AppCompatActivity {

    private ContactDbHelper dbHelper;
    private long contactId;
    private Contact contact;

    private TextView txtInitials;
    private TextView txtName;
    private TextView txtContactId;
    private TextView txtPhone;
    private TextView txtEmail;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_detail);

        View root = findViewById(R.id.detailRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        toolbar.setNavigationOnClickListener(view -> finish());

        txtInitials = findViewById(R.id.txtDetailInitials);
        txtName = findViewById(R.id.txtDetailName);
        txtContactId = findViewById(R.id.txtDetailContactId);
        txtPhone = findViewById(R.id.txtDetailPhone);
        txtEmail = findViewById(R.id.txtDetailEmail);

        dbHelper = new ContactDbHelper(this);
        contactId = getIntent().getLongExtra(ContactIntents.EXTRA_CONTACT_ID, -1L);

        MaterialButton editButton = findViewById(R.id.buttonEdit);
        editButton.setOnClickListener(view -> {
            if (contact != null) {
                startActivity(ContactIntents.editContact(this, contact.getId()));
            }
        });

        MaterialButton deleteButton = findViewById(R.id.buttonDelete);
        deleteButton.setOnClickListener(view -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Loads the contact on first open and reloads it after returning from Edit.
        loadContact();
    }

    private void loadContact() {
        contact = dbHelper.getContactById(contactId);

        if (contact == null) {
            Toast.makeText(this, R.string.contact_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtInitials.setText(contact.getInitials());
        txtName.setText(contact.getFullName());
        txtContactId.setText(getString(R.string.contact_id_value, contact.getId()));
        txtPhone.setText(contact.getPhone());
        txtEmail.setText(contact.getEmail());

        txtInitials.setContentDescription(
                getString(R.string.initials_description, contact.getInitials()));
        txtPhone.setContentDescription(getString(R.string.phone_value, contact.getPhone()));
        txtEmail.setContentDescription(getString(R.string.email_value, contact.getEmail()));
    }

    private void confirmDelete() {
        if (contact == null) {
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_contact_title)
                .setMessage(getString(R.string.delete_contact_message, contact.getFullName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteContact())
                .show();
    }

    private void deleteContact() {
        if (dbHelper.deleteContact(contact.getId())) {
            Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.delete_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
