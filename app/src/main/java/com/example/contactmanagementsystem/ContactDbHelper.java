package com.example.contactmanagementsystem;

// ContentValues nag-store sa column/value pairs para sa inserts ug updates.
import android.content.ContentValues;
// Context naghatag sa helper og access sa app's database directory.
import android.content.Context;
// Cursor nagbasa sa rows nga gi-return sa query.
import android.database.Cursor;
// SQLiteDatabase nag-expose sa insert, update, delete, ug query methods.
import android.database.sqlite.SQLiteDatabase;
// SQLiteOpenHelper nag-manage sa database creation ug versioning.
import android.database.sqlite.SQLiteOpenHelper;

// ArrayList ang concrete list nga gigamit para sa query results.
import java.util.ArrayList;
// List ang interface nga gi-return sa callers.
import java.util.List;

/**
 * Local SQLite storage para sa contacts. Kini nagsunod sa SQLiteOpenHelper CRUD pattern gikan sa
 * SQliteSample project nga gi-share sa Google Drive, adapted sa contact schema.
 */
public class ContactDbHelper extends SQLiteOpenHelper {

    // Name sa database file sulod sa app storage.
    private static final String DATABASE_NAME = "contact_manager.db";
    // Schema version; i-increment ni kung mo-change ang table structure.
    private static final int DATABASE_VERSION = 1;

    // Name sa table nga nag-store sa contacts.
    private static final String TABLE_CONTACTS = "contacts";
    // Primary-key column sa table.
    private static final String COLUMN_ID = "_id";
    // Column para sa full name sa contact.
    private static final String COLUMN_FULL_NAME = "full_name";
    // Column para sa phone number sa contact.
    private static final String COLUMN_PHONE = "phone";
    // Column para sa email address sa contact.
    private static final String COLUMN_EMAIL = "email";

    // Columns nga gi-return sa matag SELECT query.
    private static final String[] COLUMNS = {
            COLUMN_ID, COLUMN_FULL_NAME, COLUMN_PHONE, COLUMN_EMAIL
    };

    // I-pass ang database name ug version sa Android helper.
    public ContactDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Mo-run once kung first time ma-create ang database file.
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Maghimo sa contacts table nga naay auto-incrementing ID.
        db.execSQL("CREATE TABLE " + TABLE_CONTACTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FULL_NAME + " TEXT NOT NULL, "
                + COLUMN_PHONE + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT NOT NULL)");
    }

    // Mo-run kung gi-increase ang DATABASE_VERSION.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 ang initial schema. Ang future versions dapat mag-migrate sa data instead.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        // I-recreate ang table gamit ang bag-ong schema.
        onCreate(db);
    }

    /** Mag-insert og contact ug i-return ang new row ID, o -1 kung failed. */
    public long insertContact(String fullName, String phone, String email) {
        // Collect ang values para sa usa ka row.
        ContentValues values = new ContentValues();
        // I-set ang full-name column.
        values.put(COLUMN_FULL_NAME, fullName);
        // I-set ang phone column.
        values.put(COLUMN_PHONE, phone);
        // I-set ang email column.
        values.put(COLUMN_EMAIL, email);

        // I-insert ang row ug i-return ang generated ID.
        return getWritableDatabase().insert(TABLE_CONTACTS, null, values);
    }

    /** Mag-update og contact ug i-return ang true kung naay na-change nga row. */
    public boolean updateContact(Contact contact) {
        // Collect ang bag-ong values para sa row.
        ContentValues values = new ContentValues();
        // I-set ang bag-ong full name.
        values.put(COLUMN_FULL_NAME, contact.getFullName());
        // I-set ang bag-ong phone number.
        values.put(COLUMN_PHONE, contact.getPhone());
        // I-set ang bag-ong email address.
        values.put(COLUMN_EMAIL, contact.getEmail());

        // I-update ang row nga mo-match sa ID niini nga contact.
        int rows = getWritableDatabase().update(
                TABLE_CONTACTS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contact.getId())});

        // Report success kung naay row nga na-change.
        return rows > 0;
    }

    /** Mag-delete og contact ug i-return ang true kung naay na-remove nga row. */
    public boolean deleteContact(long contactId) {
        // I-delete ang row nga mo-match sa ID.
        int rows = getWritableDatabase().delete(
                TABLE_CONTACTS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contactId)});

        // Report success kung naay row nga na-remove.
        return rows > 0;
    }

    /** I-return ang tanang contact, sorted alphabetically by name. */
    public List<Contact> getAllContacts() {
        // Maghimo og empty result list.
        List<Contact> contacts = new ArrayList<>();
        // Sort case-insensitively by name, dayon by ID.
        String orderBy = COLUMN_FULL_NAME + " COLLATE NOCASE ASC, " + COLUMN_ID + " ASC";

        // Query sa tanang contact columns sa requested order.
        Cursor cursor = getReadableDatabase().query(
                TABLE_CONTACTS,
                COLUMNS,
                null,
                null,
                null,
                null,
                orderBy);

        try {
            // Libota ang tanang rows sa cursor.
            while (cursor.moveToNext()) {
                // I-convert ang current row into a Contact object.
                contacts.add(readContact(cursor));
            }
        } finally {
            // Always i-release ang cursor, bisan og mo-fail ang reading.
            cursor.close();
        }

        // I-return ang populated list.
        return contacts;
    }

    /** I-return ang usa ka contact by row ID, o null kung wala na. */
    public Contact getContactById(long contactId) {
        // Query para sa single row nga naay given ID.
        Cursor cursor = getReadableDatabase().query(
                TABLE_CONTACTS,
                COLUMNS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contactId)},
                null,
                null,
                null);

        try {
            // Check kung naay row nga gi-return ang query.
            if (cursor.moveToFirst()) {
                // I-convert ang row into a Contact object.
                return readContact(cursor);
            }
        } finally {
            // Always i-release ang cursor.
            cursor.close();
        }

        // Wala nay matching row.
        return null;
    }

    // I-convert ang current row sa cursor into a Contact object.
    private static Contact readContact(Cursor cursor) {
        return new Contact(
                // Basaha ang ID column.
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                // Basaha ang full-name column.
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                // Basaha ang phone column.
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                // Basaha ang email column.
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
    }
}
