package com.example.contactmanagementsystem;

// Bundle para sa saved state between activity lifecycles.
import android.os.Bundle;
// View ang base class sa tanang on-screen widgets.
import android.view.View;
// Toast para sa mugbo nga pop-up messages.
import android.widget.Toast;

// EdgeToEdge para maka-draw ang app luyo sa status ug navigation bars.
import androidx.activity.EdgeToEdge;
// AppCompatActivity ang backward-compatible base class sa screen.
import androidx.appcompat.app.AppCompatActivity;
// Insets nag-describe sa size sa system bars ug uban pang window areas.
import androidx.core.graphics.Insets;
// ViewCompat nag-apply sa window-inset behavior sa tanang supported Android versions.
import androidx.core.view.ViewCompat;
// WindowInsetsCompat ang version-independent window-insets API.
import androidx.core.view.WindowInsetsCompat;
// LinearLayoutManager nag-arrange sa RecyclerView items sa vertical list.
import androidx.recyclerview.widget.LinearLayoutManager;
// RecyclerView nag-display sa scrollable contact list.
import androidx.recyclerview.widget.RecyclerView;

// MaterialToolbar ang app bar nga naay title ug refresh action.
import com.google.android.material.appbar.MaterialToolbar;
// MaterialAlertDialogBuilder naghimo sa Material-style delete confirmation dialog.
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
// FloatingActionButton ang round "+" button para mag-add og contact.
import com.google.android.material.floatingactionbutton.FloatingActionButton;

// List ang collection interface nga gi-return sa database helper.
import java.util.List;

/**
 * Dashboard nga nag-list sa tanang contact ug nag-open sa add, detail, edit, ug delete flows.
 */
public class MainActivity extends AppCompatActivity implements ContactAdapter.OnContactActionListener {

    // Database helper para sa tanang contact read ug write operations.
    private ContactDbHelper dbHelper;
    // Adapter nga nag-bind sa contact data sa RecyclerView.
    private ContactAdapter adapter;
    // Scrollable list nga nagpakita sa tanang contact card.
    private RecyclerView recyclerContacts;
    // View nga ipakita kung walay contact sa database.
    private View emptyState;
    // App bar nga nagpakita sa title ug contact count.
    private MaterialToolbar toolbar;

    // Mo-run ni kung ma-create ang screen; i-set up ang UI ug listeners.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Pahibaw-a ang parent activity nga i-restore ang saved state.
        super.onCreate(savedInstanceState);
        // Request og edge-to-edge layout nga mogamit sa tibuok screen.
        EdgeToEdge.enable(this);
        // I-load ang dashboard layout para niini nga screen.
        setContentView(R.layout.activity_main);

        // Pangitaa ang root layout para ma-applyan sa window insets.
        View root = findViewById(R.id.main);
        // Register og listener nga mo-run every time mo-change ang window insets.
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            // Kuhaa ang sizes sa status ug navigation bars.
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // I-pad ang content para dili matabonan sa system bars.
            view.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom);
            // I-return ang original insets para magamit sa uban listeners.
            return insets;
        });

        // Maghimo sa helper nga nag-manage sa SQLite database.
        dbHelper = new ContactDbHelper(this);
        // Pangitaa ang toolbar sa layout.
        toolbar = findViewById(R.id.toolbar);
        // Pangitaa ang list nga magpakita sa contacts.
        recyclerContacts = findViewById(R.id.recyclerContacts);
        // Pangitaa ang placeholder view kung walay sulod ang list.
        emptyState = findViewById(R.id.emptyState);

        // Maghimo sa adapter nga mag-convert sa contacts into list items.
        adapter = new ContactAdapter(this);
        // Hatagi ang list og vertical layout manager.
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        // I-attach ang adapter para maka-display ang list og contacts.
        recyclerContacts.setAdapter(adapter);

        // Pangitaa ang floating action button para mag-add og contact.
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        // Ablihi ang add-contact screen kung i-tap ang button.
        fabAdd.setOnClickListener(view ->
                startActivity(ContactIntents.addContact(this)));

        // I-load ang toolbar menu nga naay refresh action.
        toolbar.inflateMenu(R.menu.main_menu);
        // Listen sa clicks sa toolbar menu items.
        toolbar.setOnMenuItemClickListener(item -> {
            // Check kung ang gi-tap kay refresh action.
            if (item.getItemId() == R.id.action_refresh) {
                // I-reload ang contacts gikan sa database.
                refreshContacts();
                // Sultihi ang user nga na-refresh ang list.
                Toast.makeText(this, R.string.contacts_refreshed, Toast.LENGTH_SHORT).show();
                // I-consume ang click para walay lain handler nga mo-run.
                return true;
            }
            // Ipa-fallback ang wala ma-handle nga items sa default behavior.
            return false;
        });
    }

    // Mo-run kada mobalik ang screen sa foreground.
    @Override
    protected void onResume() {
        // Pahibaw-a ang parent activity nga mo-resume normally.
        super.onResume();
        // Mag-refresh kada makita balik ang dashboard, para ang records nga gi-add,
        // gi-edit, o gi-delete sa lain screen kay makita dayon.
        refreshContacts();
    }

    // Mag-load og contacts ug mag-update sa list, empty state, ug toolbar subtitle.
    private void refreshContacts() {
        // I-load ang tanang contact gikan sa SQLite database.
        List<Contact> contacts = dbHelper.getAllContacts();
        // Ihatag ang bag-ong list sa adapter para ma-update ang screen.
        adapter.setContacts(contacts);

        // Hinumdumi kung walay contact nga gi-return ang database.
        boolean isEmpty = contacts.isEmpty();
        // Ipakita ang empty-state view kung walay contacts.
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        // Ipakita ang list kung naay at least one contact.
        recyclerContacts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        // Count sa contacts para sa toolbar subtitle.
        int count = contacts.size();
        // I-format ang subtitle gamit ang correct singular or plural text.
        toolbar.setSubtitle(getResources().getQuantityString(R.plurals.contact_count, count, count));
    }

    // Mag-handle sa tap sa contact card.
    @Override
    public void onViewContact(Contact contact) {
        // Ablihi ang read-only detail screen para niini nga contact.
        startActivity(ContactIntents.viewContact(this, contact.getId()));
    }

    // Mag-handle sa Edit action gikan sa card's overflow menu.
    @Override
    public void onEditContact(Contact contact) {
        // Ablihi ang edit screen nga pre-filled sa data niini nga contact.
        startActivity(ContactIntents.editContact(this, contact.getId()));
    }

    // Mag-handle sa Delete action gikan sa card's overflow menu.
    @Override
    public void onDeleteContact(Contact contact) {
        // Maghimo og confirmation dialog para dili accidental ang deletion.
        new MaterialAlertDialogBuilder(this)
                // I-set ang dialog title.
                .setTitle(R.string.delete_contact_title)
                // Pangutan-a kung gusto ba gyud i-delete ni nga contact.
                .setMessage(getString(R.string.delete_contact_message, contact.getFullName()))
                // Ang negative button mo-dismiss lang sa dialog.
                .setNegativeButton(R.string.cancel, null)
                // Ang positive button maoy mag-delete.
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    // I-delete ang row ug check kung successful ang database.
                    if (dbHelper.deleteContact(contact.getId())) {
                        // Confirm ang deletion gamit ang toast.
                        Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
                        // I-reload ang list para mawala ang deleted contact.
                        refreshContacts();
                    } else {
                        // Sultihi ang user nga failed ang delete.
                        Toast.makeText(this, R.string.delete_failed, Toast.LENGTH_SHORT).show();
                    }
                })
                // Ipakita ang finished dialog.
                .show();
    }

    // Mo-run ni kung ma-destroy ang screen ug dapat i-release ang resources.
    @Override
    protected void onDestroy() {
        // I-close ang database helper para ma-release ang resources.
        dbHelper.close();
        // Pahibaw-a ang parent activity nga humanon ang cleanup.
        super.onDestroy();
    }
}
