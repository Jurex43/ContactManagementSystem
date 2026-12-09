# Contact Management System

A small Android app for storing and managing personal contacts.

## Features

- Main dashboard lists every contact alphabetically in a `RecyclerView` with a custom
  `MaterialCardView` layout and initials avatar.
- Add a contact on its own screen with full name, phone number, and email address.
- Contact IDs are assigned automatically by SQLite and shown on every card and detail screen.
- Tap a card to open a detail screen. Edit from the detail screen or the card's overflow menu.
- Delete from the detail screen or the card's overflow menu, with a confirmation dialog first.
- Required-field, phone-number, and email validation before anything is saved.
- Toast feedback after every successful create, update, and delete.
- The list refreshes automatically when returning to the dashboard and can be refreshed manually
  from the toolbar.
- Light and dark theme support.

## Screens and navigation

All navigation uses explicit `Intent`s, centralized in `ContactIntents`:

| From | To | Trigger |
| --- | --- | --- |
| `MainActivity` (dashboard) | `AddContactActivity` | Floating action button |
| `MainActivity` | `ContactDetailActivity` | Tap a contact card or choose **View details** |
| `MainActivity` | `EditContactActivity` | Choose **Edit contact** in the card menu |
| `ContactDetailActivity` (view) | `EditContactActivity` | **Edit contact** button |
| `ContactDetailActivity` | Back to dashboard | Delete confirmation, then finish |

`AddContactActivity` and `EditContactActivity` share their layout and validation logic through
`ContactFormActivity`, while keeping separate create and update behaviour.

## SQLite database

The app is built on Android's `SQLiteOpenHelper`. The CRUD structure was adapted from the
`SQliteSample` Android project in the Google Drive folder supplied with the task. The sample used a
`students` table; this app uses a `contacts` table:

```sql
CREATE TABLE contacts (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    phone TEXT NOT NULL,
    email TEXT NOT NULL
);
```

The database is created on first launch as `contact_manager.db` inside the app's private storage.
`onUpgrade` is implemented for future schema changes. No network access or external database
service is required.

The helper uses `ContentValues` for inserts and updates, and `Cursor` objects for reads
(`getAllContacts` and `getContactById`). All cursors are closed in `finally` blocks.

## Project structure

- `Contact.java` – contact model and initials helper.
- `ContactDbHelper.java` – SQLite schema, create/read/update/delete operations.
- `ContactAdapter.java` – RecyclerView adapter and per-contact overflow actions.
- `ContactValidator.java` – shared form validation rules.
- `ContactIntents.java` – explicit Intents and the contact ID extra.
- `ContactFormActivity.java` – shared form UI and validation for add/edit screens.
- `AddContactActivity.java` – create screen.
- `ContactDetailActivity.java` – view screen with edit and delete actions.
- `EditContactActivity.java` – update screen.
- `MainActivity.java` – dashboard/list screen.
- `res/layout/activity_main.xml`, `item_contact.xml`, `activity_contact_form.xml`,
  `activity_contact_detail.xml` – UI.
- `ContactValidatorTest.java` – unit tests for name, phone, and email validation.

## Study guide

For a full, explained walkthrough of the code, a 7-day study plan, exercises, and defense
questions, see [STUDY_OUTLINE.md](STUDY_OUTLINE.md).

## Build and run

Open the project in Android Studio and run it on a device or emulator, or use:

```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### PC emulator

The `Medium Phone API 37.0` AVD can hang at boot on this PC. Use the working
`Contact_Phone_API_37_2` AVD instead. Double-click `START_EMULATOR.bat` to start it,
wait for Android, install the latest APK, and open the app automatically.

In Android Studio, select **Contact Phone API 37.2** in the device dropdown before
pressing **Run**.

Minimum SDK: 28. The debug APK is generated at
`app\build\outputs\apk\debug\app-debug.apk`.
