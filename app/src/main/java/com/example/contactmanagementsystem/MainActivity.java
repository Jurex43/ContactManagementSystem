package com.example.contactmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Dashboard that lists every contact and opens the add, detail, edit, and delete flows.
 */
public class MainActivity extends AppCompatActivity implements ContactAdapter.OnContactActionListener {

    private ContactDbHelper dbHelper;
    private ContactAdapter adapter;
    private RecyclerView recyclerContacts;
    private View emptyState;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom);
            return insets;
        });

        dbHelper = new ContactDbHelper(this);
        toolbar = findViewById(R.id.toolbar);
        recyclerContacts = findViewById(R.id.recyclerContacts);
        emptyState = findViewById(R.id.emptyState);

        adapter = new ContactAdapter(this);
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        recyclerContacts.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(view ->
                startActivity(ContactIntents.addContact(this)));

        toolbar.inflateMenu(R.menu.main_menu);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_refresh) {
                refreshContacts();
                Toast.makeText(this, R.string.contacts_refreshed, Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh whenever the dashboard becomes visible again, so records added,
        // edited, or deleted on another screen appear immediately.
        refreshContacts();
    }

    private void refreshContacts() {
        List<Contact> contacts = dbHelper.getAllContacts();
        adapter.setContacts(contacts);

        boolean isEmpty = contacts.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerContacts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        int count = contacts.size();
        toolbar.setSubtitle(getResources().getQuantityString(R.plurals.contact_count, count, count));
    }

    @Override
    public void onViewContact(Contact contact) {
        startActivity(ContactIntents.viewContact(this, contact.getId()));
    }

    @Override
    public void onEditContact(Contact contact) {
        startActivity(ContactIntents.editContact(this, contact.getId()));
    }

    @Override
    public void onDeleteContact(Contact contact) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_contact_title)
                .setMessage(getString(R.string.delete_contact_message, contact.getFullName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (dbHelper.deleteContact(contact.getId())) {
                        Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
                        refreshContacts();
                    } else {
                        Toast.makeText(this, R.string.delete_failed, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
