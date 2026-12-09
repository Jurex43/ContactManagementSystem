package com.example.contactmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Shared behaviour for the add and edit contact forms: toolbar, field binding,
 * validation, and feedback messages.
 */
public abstract class ContactFormActivity extends AppCompatActivity {

    private TextInputLayout nameLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout emailLayout;
    private TextInputEditText nameInput;
    private TextInputEditText phoneInput;
    private TextInputEditText emailInput;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_form);

        View root = findViewById(R.id.formRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.toolbarForm);
        toolbar.setTitle(getFormTitle());
        toolbar.setNavigationOnClickListener(view -> finish());

        nameLayout = findViewById(R.id.inputLayoutName);
        phoneLayout = findViewById(R.id.inputLayoutPhone);
        emailLayout = findViewById(R.id.inputLayoutEmail);
        nameInput = findViewById(R.id.inputName);
        phoneInput = findViewById(R.id.inputPhone);
        emailInput = findViewById(R.id.inputEmail);

        MaterialButton saveButton = findViewById(R.id.buttonSave);
        saveButton.setOnClickListener(view -> submitForm());
    }

    /** Title shown at the top of the form. */
    protected abstract @StringRes int getFormTitle();

    /** Called only after every required field has passed validation. */
    protected abstract void saveContact(String fullName, String phone, String email);

    protected final void setFormTitle(CharSequence title) {
        toolbar.setTitle(title);
    }

    protected final void populateForm(Contact contact) {
        nameInput.setText(contact.getFullName());
        phoneInput.setText(contact.getPhone());
        emailInput.setText(contact.getEmail());
        nameInput.setSelection(nameInput.length());
    }

    protected final void showFormError(@StringRes int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void submitForm() {
        nameLayout.setError(null);
        phoneLayout.setError(null);
        emailLayout.setError(null);

        String name = textOf(nameInput);
        String phone = textOf(phoneInput);
        String email = textOf(emailInput);

        boolean validName = ContactValidator.isValidName(name);
        boolean validPhone = ContactValidator.isValidPhone(phone);
        boolean validEmail = ContactValidator.isValidEmail(email);

        if (!validName) {
            nameLayout.setError(getString(R.string.error_name_required));
        }
        if (!validPhone) {
            phoneLayout.setError(getString(phone.isEmpty()
                    ? R.string.error_phone_required
                    : R.string.error_phone_invalid));
        }
        if (!validEmail) {
            emailLayout.setError(getString(email.isEmpty()
                    ? R.string.error_email_required
                    : R.string.error_email_invalid));
        }

        if (!validName) {
            nameInput.requestFocus();
        } else if (!validPhone) {
            phoneInput.requestFocus();
        } else if (!validEmail) {
            emailInput.requestFocus();
        } else {
            saveContact(name, phone, email);
        }
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
