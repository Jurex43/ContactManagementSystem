package com.example.contactmanagementsystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Displays contacts in a list and forwards view/edit/delete actions to the activity. */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    public interface OnContactActionListener {
        void onViewContact(Contact contact);

        void onEditContact(Contact contact);

        void onDeleteContact(Contact contact);
    }

    private final List<Contact> contacts = new ArrayList<>();
    private final OnContactActionListener listener;

    public ContactAdapter(OnContactActionListener listener) {
        this.listener = listener;
    }

    /** Replaces the list with the latest contacts from the database. */
    public void setContacts(List<Contact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        holder.bind(contacts.get(position));
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    private void showContactMenu(View anchor, Contact contact) {
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        popup.inflate(R.menu.contact_actions);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.action_view) {
                listener.onViewContact(contact);
                return true;
            } else if (itemId == R.id.action_edit) {
                listener.onEditContact(contact);
                return true;
            } else if (itemId == R.id.action_delete) {
                listener.onDeleteContact(contact);
                return true;
            }
            return false;
        });
        popup.show();
    }

    class ContactViewHolder extends RecyclerView.ViewHolder {

        private final TextView txtInitials;
        private final TextView txtName;
        private final TextView txtContactId;
        private final TextView txtPhone;
        private final TextView txtEmail;
        private final ImageButton btnMore;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            txtInitials = itemView.findViewById(R.id.txtInitials);
            txtName = itemView.findViewById(R.id.txtName);
            txtContactId = itemView.findViewById(R.id.txtContactId);
            txtPhone = itemView.findViewById(R.id.txtPhone);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            btnMore = itemView.findViewById(R.id.btnMore);
        }

        void bind(Contact contact) {
            Context context = itemView.getContext();

            txtInitials.setText(contact.getInitials());
            txtName.setText(contact.getFullName());
            txtContactId.setText(context.getString(R.string.contact_id_value, contact.getId()));
            txtContactId.setContentDescription(
                    context.getString(R.string.contact_id_description, contact.getId()));
            txtPhone.setText(contact.getPhone());
            txtPhone.setContentDescription(
                    context.getString(R.string.phone_value, contact.getPhone()));
            txtEmail.setText(contact.getEmail());
            txtEmail.setContentDescription(
                    context.getString(R.string.email_value, contact.getEmail()));
            btnMore.setContentDescription(context.getString(
                    R.string.more_options_for, contact.getFullName()));

            itemView.setOnClickListener(view -> listener.onViewContact(contact));
            btnMore.setOnClickListener(view -> showContactMenu(btnMore, contact));
        }
    }
}
