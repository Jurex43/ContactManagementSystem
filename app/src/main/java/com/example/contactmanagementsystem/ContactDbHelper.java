package com.example.contactmanagementsystem;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Local SQLite storage for contacts. This follows the SQLiteOpenHelper CRUD pattern from the
 * SQliteSample project shared in Google Drive, adapted to the contact schema.
 */
public class ContactDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "contact_manager.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_CONTACTS = "contacts";
    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_EMAIL = "email";

    private static final String[] COLUMNS = {
            COLUMN_ID, COLUMN_FULL_NAME, COLUMN_PHONE, COLUMN_EMAIL
    };

    public ContactDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CONTACTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FULL_NAME + " TEXT NOT NULL, "
                + COLUMN_PHONE + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the initial schema. Future versions should migrate data instead.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    /** Inserts a contact and returns its new row ID, or -1 if the insert failed. */
    public long insertContact(String fullName, String phone, String email) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_EMAIL, email);

        return getWritableDatabase().insert(TABLE_CONTACTS, null, values);
    }

    /** Updates a contact and returns true when an existing row was changed. */
    public boolean updateContact(Contact contact) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, contact.getFullName());
        values.put(COLUMN_PHONE, contact.getPhone());
        values.put(COLUMN_EMAIL, contact.getEmail());

        int rows = getWritableDatabase().update(
                TABLE_CONTACTS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contact.getId())});

        return rows > 0;
    }

    /** Deletes a contact and returns true when an existing row was removed. */
    public boolean deleteContact(long contactId) {
        int rows = getWritableDatabase().delete(
                TABLE_CONTACTS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contactId)});

        return rows > 0;
    }

    /** Returns every contact, sorted alphabetically by name. */
    public List<Contact> getAllContacts() {
        List<Contact> contacts = new ArrayList<>();
        String orderBy = COLUMN_FULL_NAME + " COLLATE NOCASE ASC, " + COLUMN_ID + " ASC";

        Cursor cursor = getReadableDatabase().query(
                TABLE_CONTACTS,
                COLUMNS,
                null,
                null,
                null,
                null,
                orderBy);

        try {
            while (cursor.moveToNext()) {
                contacts.add(readContact(cursor));
            }
        } finally {
            cursor.close();
        }

        return contacts;
    }

    /** Returns one contact by row ID, or null when it no longer exists. */
    public Contact getContactById(long contactId) {
        Cursor cursor = getReadableDatabase().query(
                TABLE_CONTACTS,
                COLUMNS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(contactId)},
                null,
                null,
                null);

        try {
            if (cursor.moveToFirst()) {
                return readContact(cursor);
            }
        } finally {
            cursor.close();
        }

        return null;
    }

    private static Contact readContact(Cursor cursor) {
        return new Contact(
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
    }
}
