package com.example.contactmanagementsystem;

// Bundle nag-carry sa saved state into onCreate.
import android.os.Bundle;
// View gigamit para sa root layout ug inset handling.
import android.view.View;
// Toast nagpakita sa validation ug save messages.
import android.widget.Toast;

// EdgeToEdge nag-draw sa screen luyo sa system bars.
import androidx.activity.EdgeToEdge;
// Nullable nag-document nga ang saved state pwede null.
import androidx.annotation.Nullable;
// StringRes nag-mark sa parameters nga string resource IDs.
import androidx.annotation.StringRes;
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
// MaterialButton ang save button.
import com.google.android.material.button.MaterialButton;
// TextInputEditText ang editable text sulod sa matag field.
import com.google.android.material.textfield.TextInputEditText;
// TextInputLayout nag-wrap sa field ug nagpakita sa error message.
import com.google.android.material.textfield.TextInputLayout;

/**
 * Shared behavior para sa add ug edit contact forms: toolbar, field binding,
 * validation, ug feedback messages.
 */
public abstract class ContactFormActivity extends AppCompatActivity {

    // Wrapper sa name field, gigamit para magpakita og errors.
    private TextInputLayout nameLayout;
    // Wrapper sa phone field, gigamit para magpakita og errors.
    private TextInputLayout phoneLayout;
    // Wrapper sa email field, gigamit para magpakita og errors.
    private TextInputLayout emailLayout;
    // Editable input para sa name.
    private TextInputEditText nameInput;
    // Editable input para sa phone.
    private TextInputEditText phoneInput;
    // Editable input para sa email.
    private TextInputEditText emailInput;
    // Toolbar nga gi-share sa add ug edit screens.
    private MaterialToolbar toolbar;

    // Mag-build sa shared form layout ug mag-wire sa mga view.
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Pahibaw-a ang parent activity nga i-restore ang saved state.
        super.onCreate(savedInstanceState);
        // Request og edge-to-edge layout.
        EdgeToEdge.enable(this);
        // I-load ang shared contact form layout.
        setContentView(R.layout.activity_contact_form);

        // Pangitaa ang root layout para sa inset handling.
        View root = findViewById(R.id.formRoot);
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
        toolbar = findViewById(R.id.toolbarForm);
        // Gamita ang title nga gihatag sa concrete add o edit screen.
        toolbar.setTitle(getFormTitle());
        // Himoa nga mo-close ang back arrow sa form.
        toolbar.setNavigationOnClickListener(view -> finish());

        // Pangitaa ang name field wrapper.
        nameLayout = findViewById(R.id.inputLayoutName);
        // Pangitaa ang phone field wrapper.
        phoneLayout = findViewById(R.id.inputLayoutPhone);
        // Pangitaa ang email field wrapper.
        emailLayout = findViewById(R.id.inputLayoutEmail);
        // Pangitaa ang name input.
        nameInput = findViewById(R.id.inputName);
        // Pangitaa ang phone input.
        phoneInput = findViewById(R.id.inputPhone);
        // Pangitaa ang email input.
        emailInput = findViewById(R.id.inputEmail);

        // Pangitaa ang save button.
        MaterialButton saveButton = findViewById(R.id.buttonSave);
        // Validate ug save kung i-tap ang button.
        saveButton.setOnClickListener(view -> submitForm());
    }

    /** Title nga ipakita sa taas sa form. */
    protected abstract @StringRes int getFormTitle();

    /** Tawgon lang kung ang tanang required fields kay nakapasar sa validation. */
    protected abstract void saveContact(String fullName, String phone, String email);

    // Para makausab ang subclasses sa toolbar title after loading data.
    protected final void setFormTitle(CharSequence title) {
        // I-update ang toolbar text.
        toolbar.setTitle(title);
    }

    // Filli ang form sa values sa existing contact.
    protected final void populateForm(Contact contact) {
        // Copy ang name ngadto sa name field.
        nameInput.setText(contact.getFullName());
        // Copy ang phone number ngadto sa phone field.
        phoneInput.setText(contact.getPhone());
        // Copy ang email address ngadto sa email field.
        emailInput.setText(contact.getEmail());
        // Ibutang ang cursor sa dulo sa name.
        nameInput.setSelection(nameInput.length());
    }

    // Magpakita og mubo nga error message.
    protected final void showFormError(@StringRes int message) {
        // Ipakita ang string resource sa toast.
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // Validate sa tanang fields, magpakita og errors, o mag-save sa contact.
    private void submitForm() {
        // Clear ang previous name error.
        nameLayout.setError(null);
        // Clear ang previous phone error.
        phoneLayout.setError(null);
        // Clear ang previous email error.
        emailLayout.setError(null);

        // Basaha ug trim ang name.
        String name = textOf(nameInput);
        // Basaha ug trim ang phone number.
        String phone = textOf(phoneInput);
        // Basaha ug trim ang email address.
        String email = textOf(emailInput);

        // Check kung dili blank ang name.
        boolean validName = ContactValidator.isValidName(name);
        // Check kung 7 hangtod 15 digits ang phone number.
        boolean validPhone = ContactValidator.isValidPhone(phone);
        // Check kung valid ang shape sa email address.
        boolean validEmail = ContactValidator.isValidEmail(email);

        // Magpakita og name error kung invalid ang name.
        if (!validName) {
            nameLayout.setError(getString(R.string.error_name_required));
        }
        // Magpakita og phone error kung invalid ang phone number.
        if (!validPhone) {
            phoneLayout.setError(getString(phone.isEmpty()
                    ? R.string.error_phone_required
                    : R.string.error_phone_invalid));
        }
        // Magpakita og email error kung invalid ang email address.
        if (!validEmail) {
            emailLayout.setError(getString(email.isEmpty()
                    ? R.string.error_email_required
                    : R.string.error_email_invalid));
        }

        // I-focus ang first invalid field.
        if (!validName) {
            nameInput.requestFocus();
        } else if (!validPhone) {
            phoneInput.requestFocus();
        } else if (!validEmail) {
            emailInput.requestFocus();
        } else {
            // Valid ang tanang fields, so i-save ang contact.
            saveContact(name, phone, email);
        }
    }

    // I-return ang trimmed text sa input, o empty string kung null.
    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
