package com.example.contactmanagementsystem;

// Context para makakuha og resources ug layout inflater.
import android.content.Context;
// LayoutInflater nag-convert sa XML layouts into View objects.
import android.view.LayoutInflater;
// View ang base class sa mga widgets.
import android.view.View;
// ViewGroup ang parent container sa inflated layouts.
import android.view.ViewGroup;
// ImageButton ang overflow ("more") button sa matag card.
import android.widget.ImageButton;
// PopupMenu nagpakita sa view/edit/delete actions.
import android.widget.PopupMenu;
// TextView nag-display og text sa list item.
import android.widget.TextView;

// NonNull nag-mark sa parameters nga dapat dili null.
import androidx.annotation.NonNull;
// RecyclerView naghatag sa adapter ug ViewHolder base classes.
import androidx.recyclerview.widget.RecyclerView;

// ArrayList ang concrete list nga gigamit para sa contacts.
import java.util.ArrayList;
// List ang interface nga gigamit sa callers.
import java.util.List;

/** Nag-display sa contacts sa list ug nag-forward sa view/edit/delete actions sa activity. */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    // Callback interface nga gi-implement sa MainActivity.
    public interface OnContactActionListener {
        // Tawgon kung gusto sa user nga i-view ang contact.
        void onViewContact(Contact contact);

        // Tawgon kung gusto sa user nga i-edit ang contact.
        void onEditContact(Contact contact);

        // Tawgon kung gusto sa user nga i-delete ang contact.
        void onDeleteContact(Contact contact);
    }

    // Backing list sa contacts nga currently gipakita sa adapter.
    private final List<Contact> contacts = new ArrayList<>();
    // Activity nga makadawat sa actions sa user.
    private final OnContactActionListener listener;

    // I-store ang listener nga gihatag sa activity.
    public ContactAdapter(OnContactActionListener listener) {
        this.listener = listener;
    }

    /** Ilisan ang list sa pinakabag-ong contacts gikan sa database. */
    public void setContacts(List<Contact> newContacts) {
        // Tangtanga ang old contacts.
        contacts.clear();
        // I-add ang freshly loaded contacts.
        contacts.addAll(newContacts);
        // Sultihi ang RecyclerView nga i-redraw ang tanang item.
        notifyDataSetChanged();
    }

    // Maghimo og bag-ong ViewHolder pinaagi sa pag-inflate og contact card.
    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // I-inflate ang item_contact.xml nga dili pa i-attach.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        // I-wrap ang inflated view sa ViewHolder.
        return new ContactViewHolder(view);
    }

    // I-bind ang contact sa given position ngadto sa ViewHolder.
    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        // Copy ang contact data ngadto sa views sa row.
        holder.bind(contacts.get(position));
    }

    // Sultihi ang RecyclerView kung pila ka rows ang i-display.
    @Override
    public int getItemCount() {
        // Usa ka row per contact.
        return contacts.size();
    }

    // Maghimo ug magpakita sa overflow menu para sa usa ka contact card.
    private void showContactMenu(View anchor, Contact contact) {
        // Maghimo og popup nga naka-anchor sa "more" button.
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        // I-load ang view/edit/delete menu items.
        popup.inflate(R.menu.contact_actions);
        // Handle sa clicks sa popup items.
        popup.setOnMenuItemClickListener(item -> {
            // Basaha ang ID sa gi-tap nga item.
            int itemId = item.getItemId();

            // I-forward ang view action sa activity.
            if (itemId == R.id.action_view) {
                listener.onViewContact(contact);
                // I-consume ang click.
                return true;
            // I-forward ang edit action sa activity.
            } else if (itemId == R.id.action_edit) {
                listener.onEditContact(contact);
                // I-consume ang click.
                return true;
            // I-forward ang delete action sa activity.
            } else if (itemId == R.id.action_delete) {
                listener.onDeleteContact(contact);
                // I-consume ang click.
                return true;
            }
            // Ipa-default ang handling sa unknown items.
            return false;
        });
        // Ipakita ang popup menu.
        popup.show();
    }

    // Nag-hold sa references sa views sulod sa contact card.
    class ContactViewHolder extends RecyclerView.ViewHolder {

        // TextView nga nagpakita sa contact's initials.
        private final TextView txtInitials;
        // TextView nga nagpakita sa full name.
        private final TextView txtName;
        // TextView nga nagpakita sa database ID.
        private final TextView txtContactId;
        // TextView nga nagpakita sa phone number.
        private final TextView txtPhone;
        // TextView nga nagpakita sa email address.
        private final TextView txtEmail;
        // Button nga mo-open sa overflow menu.
        private final ImageButton btnMore;

        // Pangitaa ang tanang child views once kung ma-create ang row.
        ContactViewHolder(@NonNull View itemView) {
            // I-store ang row view sa ViewHolder base class.
            super(itemView);
            // Pangitaa ang initials label.
            txtInitials = itemView.findViewById(R.id.txtInitials);
            // Pangitaa ang name label.
            txtName = itemView.findViewById(R.id.txtName);
            // Pangitaa ang ID label.
            txtContactId = itemView.findViewById(R.id.txtContactId);
            // Pangitaa ang phone label.
            txtPhone = itemView.findViewById(R.id.txtPhone);
            // Pangitaa ang email label.
            txtEmail = itemView.findViewById(R.id.txtEmail);
            // Pangitaa ang overflow button.
            btnMore = itemView.findViewById(R.id.btnMore);
        }

        // I-copy ang values sa usa ka contact ngadto sa views niini nga row.
        void bind(Contact contact) {
            // I-cache ang context para sa resource lookups.
            Context context = itemView.getContext();

            // Ipakita ang generated initials.
            txtInitials.setText(contact.getInitials());
            // Ipakita ang full name.
            txtName.setText(contact.getFullName());
            // Ipakita ang database ID.
            txtContactId.setText(context.getString(R.string.contact_id_value, contact.getId()));
            // I-describe ang ID para sa screen readers.
            txtContactId.setContentDescription(
                    context.getString(R.string.contact_id_description, contact.getId()));
            // Ipakita ang phone number.
            txtPhone.setText(contact.getPhone());
            // I-describe ang phone number para sa screen readers.
            txtPhone.setContentDescription(
                    context.getString(R.string.phone_value, contact.getPhone()));
            // Ipakita ang email address.
            txtEmail.setText(contact.getEmail());
            // I-describe ang email address para sa screen readers.
            txtEmail.setContentDescription(
                    context.getString(R.string.email_value, contact.getEmail()));
            // I-describe ang overflow button para sa screen readers.
            btnMore.setContentDescription(context.getString(
                    R.string.more_options_for, contact.getFullName()));

            // Tap anywhere sa card para mo-open sa detail screen.
            itemView.setOnClickListener(view -> listener.onViewContact(contact));
            // Tap sa overflow button para mo-open sa action menu.
            btnMore.setOnClickListener(view -> showContactMenu(btnMore, contact));
        }
    }
}
