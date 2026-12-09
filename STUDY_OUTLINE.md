# Study Outline — Contact Management System

A complete, explained study guide for this Android contact manager. It is written for two
audiences:

- **Students preparing a demo or defense** — the explanations give you the words to describe
  every design decision in the app.
- **Anyone learning Android from this codebase** — each part pairs a concept with the exact
  file and method where it is used, then gives exercises to prove you understood it.

The guide follows the way data actually moves through the app: screen → adapter → database
helper → SQLite → model → screen. If you understand that loop, you understand the whole project.

---

## How to use this outline

1. Work through Parts 0–3 in order. They are the core of the app.
2. Read the referenced files with the guide open beside them.
3. Answer the checkpoint questions **before** looking at the answers in Part 8.
4. Do the exercises — typing the code yourself is what makes the knowledge stick.
5. Use Appendix A as a 7-day schedule and Appendix B as a command reference.

Each part ends with:

- **Checkpoint** — things you should be able to explain or do without notes.
- **Exercises** — small changes that force you to apply the concept.

---

## Part 0: Orientation

### 0.1 What the app does

The app stores personal contacts in a local SQLite database. It is deliberately small, but it
covers the full CRUD cycle (Create, Read, Update, Delete) that most data-driven apps need.

| Feature | Screen | Where it lives |
| --- | --- | --- |
| List all contacts alphabetically | `MainActivity` (`activity_main.xml`) | `ContactAdapter`, `ContactDbHelper.getAllContacts()` |
| Add a contact | `AddContactActivity` | `ContactFormActivity` + `insertContact()` |
| View one contact | `ContactDetailActivity` | `getContactById()` |
| Edit a contact | `EditContactActivity` | `getContactById()` + `updateContact()` |
| Delete a contact | Detail screen or card menu | `deleteContact()` + confirmation dialog |
| Validation | Add/Edit forms | `ContactValidator` |
| Refresh list manually | Toolbar menu | `refreshContacts()` |

**Why this matters:** the app never keeps a "master copy" of contacts in memory. Every screen
reads from the database when it becomes visible. That is why the list is always correct even
after editing or deleting on another screen.

### 0.2 Architecture at a glance

```
┌────────────────────────────────────────────┐
│ Activities — UI controllers                │
│ MainActivity · AddContactActivity          │
│ EditContactActivity · ContactDetailActivity│
└───────────────┬────────────────────────────┘
                │ calls methods, never SQL
┌───────────────▼────────────────────────────┐
│ ContactDbHelper — data access layer        │
│ insert · update · delete · getAllContacts  │
└───────────────┬────────────────────────────┘
                │ SQL
┌───────────────▼────────────────────────────┐
│ SQLite — contact_manager.db → contacts     │
└────────────────────────────────────────────┘

Supporting classes:
Contact (model) · ContactAdapter (list binding)
ContactValidator (rules) · ContactIntents (navigation)
```

**Explanation:** this is a small layered design. The UI layer knows *what* it wants ("give me all
contacts") but not *how* the data is stored. All SQL is isolated in `ContactDbHelper`. The model
class `Contact` carries data between layers. This separation is the main architectural point you
should be able to explain.

### 0.3 File map

| File | Responsibility | Key members |
| --- | --- | --- |
| `Contact.java` | Immutable data model for one contact | `getId`, `getFullName`, `getPhone`, `getEmail`, `getInitials` |
| `ContactDbHelper.java` | Schema + all CRUD/SQL | `onCreate`, `onUpgrade`, `insertContact`, `updateContact`, `deleteContact`, `getAllContacts`, `getContactById`, `readContact` |
| `ContactAdapter.java` | Binds a `List<Contact>` to the `RecyclerView` | `setContacts`, `onCreateViewHolder`, `onBindViewHolder`, `getItemCount`, `showContactMenu` |
| `ContactValidator.java` | Pure validation rules shared by screens and tests | `isValidName`, `isValidPhone`, `isValidEmail` |
| `ContactIntents.java` | Centralized explicit intents and the ID extra | `EXTRA_CONTACT_ID`, `addContact`, `viewContact`, `editContact` |
| `ContactFormActivity.java` | Shared add/edit form behavior | `submitForm`, `populateForm`, `saveContact` (abstract) |
| `AddContactActivity.java` | Create flow | `saveContact` → `insertContact()` |
| `EditContactActivity.java` | Update flow | loads contact, `saveContact` → `updateContact()` |
| `ContactDetailActivity.java` | Read-one flow, edit/delete entry points | `loadContact`, `confirmDelete`, `deleteContact` |
| `MainActivity.java` | Dashboard, list, refresh, delete | `refreshContacts` |
| `AndroidManifest.xml` | Declares activities, launcher, theme, backup rules | `<activity>` entries |
| `res/layout/*.xml` | Screen and row layouts | `activity_main`, `item_contact`, `activity_contact_form`, `activity_contact_detail` |
| `res/values/strings.xml` | All user-facing text, plurals, format strings | `contact_count`, `contact_id_value`, errors |
| `res/menu/*.xml` | Toolbar menu and per-card popup menu | `main_menu`, `contact_actions` |
| `ContactValidatorTest.java` | JUnit tests for validation | valid/invalid phone, email, name cases |

### 0.4 Running the app

```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.contactmanagementsystem/.MainActivity
```

On this PC, `START_EMULATOR.bat` does all three steps using the `Contact_Phone_API_37_2` AVD
(the README notes that `Medium Phone API 37.0` can hang at boot).

**What to observe while it runs:** add two contacts with names in different cases (for example
`alice` and `Bob`). The list sorts case-insensitively. Kill the app and reopen it — the contacts
are still there, because they live on disk, not in memory.

### Part 0 checkpoint

- [ ] Draw the three-layer diagram from memory.
- [ ] Name the class that contains every SQL statement.
- [ ] Explain why `MainActivity` refreshes in `onResume` instead of `onCreate`.
- [ ] Locate the database file path on the device.

### Part 0 exercises

1. Add a third contact and watch where it appears in the alphabetical order.
2. Open the database with one of the methods in Part 3.5 and confirm all three rows exist.
3. Uninstall the app, reinstall it, and confirm the data is gone. Explain why.

---

## Part 1: Android fundamentals in this app

### 1.1 Activities and the lifecycle

An **Activity** is one screen with its own lifecycle. Android creates, shows, hides, and destroys
activities as the user navigates and as the system needs memory.

```
onCreate → onStart → onResume → (running) → onPause → onStop → onDestroy
```

How this app uses the lifecycle:

- **`onCreate`** — inflate the layout, find views, create the `ContactDbHelper`, wire listeners.
  Example: `MainActivity.onCreate()` lines 32–71.
- **`onResume`** — the screen is visible and interactive again. `MainActivity` reloads the list
  here (line 78) so contacts added, edited, or deleted on another screen appear immediately.
  `ContactDetailActivity` does the same (lines 69–73) so the detail page shows edits when you
  come back from the edit screen.
- **`onDestroy`** — release the database helper with `dbHelper.close()`. The OS may destroy an
  activity at any time, and leaving the SQLite handle open wastes resources.

**Rotation:** rotating the device destroys and recreates the activity. The list survives because
`onResume` re-queries the database. Unsubmitted text in the add/edit form does **not** survive,
because the app does not implement `onSaveInstanceState` for the form fields — a known limitation
and a good exercise.

### 1.2 Intents and navigation

An **Intent** is Android's message object for starting another component. This app uses only
**explicit intents** — the target class is named directly:

```java
new Intent(context, ContactDetailActivity.class)
```

Explicit intents are safe inside your own app. **Implicit intents** name an action instead
(`ACTION_DIAL`, `ACTION_SEND`) and let the system choose an app; the app does not use them yet.

The contact ID travels as an extra:

```java
public static final String EXTRA_CONTACT_ID =
        "com.example.contactmanagementsystem.extra.CONTACT_ID";

new Intent(context, ContactDetailActivity.class).putExtra(EXTRA_CONTACT_ID, contactId)
```

The receiving screen reads it with a default:

```java
contactId = getIntent().getLongExtra(ContactIntents.EXTRA_CONTACT_ID, -1L);
```

**Why centralize intents in `ContactIntents`?** Three screens navigate to the detail and edit
screens. If the extra key were typed by hand in each place, one typo would produce a silent
`-1` ID. A single constant and factory methods eliminate that class of bug.

Navigation is also controlled by `finish()`. After saving, `AddContactActivity` calls
`finish()` to pop itself off the back stack and return to the dashboard, whose `onResume` then
refreshes the list.

### 1.3 The manifest

`AndroidManifest.xml` tells Android what exists in the app:

- `MainActivity` has the `MAIN` / `LAUNCHER` intent filter and `android:exported="true"`, because
  the launcher must be able to start it.
- The other activities are `android:exported="false"` — only this app can start them. This is a
  security default worth explaining in a defense.
- `android:parentActivityName=".MainActivity"` documents the logical parent for Up navigation.
- `android:windowSoftInputMode="adjustResize"` on the form screens keeps the save button visible
  when the keyboard opens.
- `allowBackup="true"` plus `backup_rules.xml` and `dataExtractionRules.xml` opt the app into
  Android's backup system.

### 1.4 Resources

Nothing user-visible is hard-coded in Java; it all comes from `res/`:

- **`strings.xml`** — every label and message, including formatted strings such as
  `contact_id_value` (`Contact ID: %1$d`) and the `contact_count` plurals. Keeping text here is
  what makes translation possible.
- **`values/colors.xml` and `values/themes.xml`** plus `values-night/` — light and dark themes.
- **`drawable/`** — vector icons (add, edit, delete, phone, email, refresh, empty state).
- **`menu/`** — the toolbar menu (`main_menu.xml`) and the per-card popup menu
  (`contact_actions.xml`).

### 1.5 Edge-to-edge and insets

Modern Android lets the app draw behind the status and navigation bars. Calling
`EdgeToEdge.enable(this)` turns that on. The app then applies padding equal to the system bar
sizes:

```java
ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
    view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
    return insets;
});
```

Without this, content would sit underneath the status bar. The listener runs again when the
insets change (rotation, keyboard, cutout), so the padding stays correct.

### 1.6 Feedback: toasts, dialogs, menus

- **Toast** — short, non-blocking confirmation (`Contact added`, `Contact updated`). Used by the
  add/edit/delete flows.
- **`MaterialAlertDialogBuilder`** — blocking confirmation. Delete is destructive, so the app
  asks `Delete <name>? This can't be undone.` before calling the database.
- **`PopupMenu`** — the three-dot button on each card offers View details / Edit contact /
  Delete contact. The adapter forwards these choices to the activity through a listener
  interface (see Part 2).

### Part 1 checkpoint

- [ ] Explain `onCreate` vs `onResume` vs `onDestroy` using this app's code.
- [ ] Explain why the contact ID is passed in an Intent extra.
- [ ] Explain why only `MainActivity` is exported.
- [ ] Explain what would happen without the window-insets listener.

### Part 1 exercises

1. Add a toolbar action that opens the system dialer with the contact's phone number. Use
   `Intent.ACTION_DIAL` (no permission required) and explain why it is implicit.
2. Rotate the device on the add screen. Note that entered text is lost, then fix it with
   `onSaveInstanceState` / `onRestoreInstanceState` (hint: the form inputs already have IDs).
3. Add a "Share" action using `Intent.ACTION_SEND`.

---

## Part 2: UI layer — RecyclerView and the adapter

### 2.1 Why RecyclerView

A contact list can contain hundreds of rows. `RecyclerView` only creates enough row views to
fill the screen and **recycles** them as you scroll. That is why the adapter has three jobs:

1. **`onCreateViewHolder`** — inflate a new row layout when no recycled one is available.
2. **`onBindViewHolder`** — fill an existing row with the data for a position.
3. **`getItemCount`** — tell the list how many items exist.

### 2.2 The ViewHolder pattern

`ContactAdapter.ContactViewHolder` caches the result of `findViewById` for one row. Scrolling
rebinds the same views instead of re-inflating XML and searching the view tree again. This is
the performance reason the pattern exists.

```java
void bind(Contact contact) {
    txtInitials.setText(contact.getInitials());
    txtName.setText(contact.getFullName());
    txtContactId.setText(context.getString(R.string.contact_id_value, contact.getId()));
    ...
    itemView.setOnClickListener(view -> listener.onViewContact(contact));
    btnMore.setOnClickListener(view -> showContactMenu(btnMore, contact));
}
```

Note that click listeners are set in `bind`, not in the constructor, because the contact for a
row changes as it is recycled. Capturing the current `contact` in the lambda (or reading the
adapter position) is essential; a listener from the constructor would not know which contact
was tapped.

### 2.3 Updating the list

```java
public void setContacts(List<Contact> newContacts) {
    contacts.clear();
    contacts.addAll(newContacts);
    notifyDataSetChanged();
}
```

**Explanation:** the adapter owns a mutable copy. Clearing and refilling it prevents the caller
from mutating the adapter's internals. `notifyDataSetChanged()` tells RecyclerView that
everything changed, so it rebinds all visible rows. This is simple and correct, but it loses
scroll animations and rebinds more than necessary. `DiffUtil` or `ListAdapter` is the modern
alternative — a good "how would you improve this?" answer.

### 2.4 The listener interface

```java
public interface OnContactActionListener {
    void onViewContact(Contact contact);
    void onEditContact(Contact contact);
    void onDeleteContact(Contact contact);
}
```

**Why an interface?** The adapter's job is presentation, not navigation or dialogs. The activity
implements the interface, so the adapter can stay reusable and testable. This is a tiny example
of **inversion of control**: the adapter calls back into the activity instead of hard-coding it.

### 2.5 Empty state and count

`MainActivity.refreshContacts()` toggles visibility:

```java
boolean isEmpty = contacts.isEmpty();
emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
recyclerContacts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
```

The toolbar subtitle uses a plural resource:

```java
toolbar.setSubtitle(getResources().getQuantityString(R.plurals.contact_count, count, count));
```

`getQuantityString` picks the singular or plural form based on the number, and the extra `count`
argument fills the `%d` placeholder.

### 2.6 Accessibility

The adapter and detail screen set `contentDescription` values such as `More options for Jane`,
`Phone: +63 917 123 4567`, and `Initials JD`. Screen readers announce what the icon or text
means instead of reading raw values. This is easy marks in a defense and a real usability win.

### Part 2 checkpoint

- [ ] Explain view recycling and why `setTag`/ViewHolder caches matter.
- [ ] Explain why `notifyDataSetChanged` is simple but not optimal.
- [ ] Explain how a tap on a card reaches `MainActivity.onViewContact`.
- [ ] Explain the difference between the toolbar menu and the popup menu.

### Part 2 exercises

1. Replace `notifyDataSetChanged` with `DiffUtil` and observe the animation.
2. Add a search box that filters `contacts` as the user types (start with a simple
   `String.contains` filter, then upgrade to a SQL `LIKE` query).
3. Add a "favorite" flag to the model and show a star on favorited cards.

---

## Part 3: Data layer — SQLite (the core)

### 3.1 Why SQLite

Android ships a full SQLite engine inside the OS. It stores an entire relational database in one
file, supports real SQL queries, transactions, indexes, and constraints, and needs no server or
network.

Compare the alternatives:

| Option | Best for | Why not here |
| --- | --- | --- |
| `SharedPreferences` | A few settings (theme, last tab) | Key-value only, no queries, no rows, no sorting |
| Plain file / JSON | Small, simple documents | You would hand-write parsing, searching, sorting, and crash-safe writes |
| SQLite (this app) | Structured lists with CRUD | Slightly more boilerplate, but correct and scalable |
| Room | Production Android apps | A convenience layer over SQLite; unnecessary for this project's size |

### 3.2 `SQLiteOpenHelper`

`ContactDbHelper` extends `SQLiteOpenHelper`. This class manages the database file's lifecycle:

- The **constructor** (`context`, name, factory, version) only records how to open the file.
  Nothing happens yet.
- The first call to `getReadableDatabase()` or `getWritableDatabase()` actually opens the file,
  creating it if needed. This is called **lazy initialization**.
- **`onCreate`** runs once, the first time the file is created. It executes the `CREATE TABLE`.
- **`onUpgrade`** runs when the version stored in the file is lower than `DATABASE_VERSION`.

```java
private static final String DATABASE_NAME = "contact_manager.db";
private static final int DATABASE_VERSION = 1;
```

The version number is the app's schema contract. If you add a column and forget to bump the
version, existing installs will not run the migration.

### 3.3 The schema explained

```sql
CREATE TABLE contacts (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    phone TEXT NOT NULL,
    email TEXT NOT NULL
);
```

- `_id` — the primary key. Android conventionally names it `_id`; cursor adapters and
  `RecyclerView` stable-ID support expect that name.
- `INTEGER PRIMARY KEY` — SQLite's row ID alias, automatically unique and indexed.
- `AUTOINCREMENT` — guarantees monotonically increasing IDs that are **never reused**, even
  after the highest row is deleted. Without it, SQLite may reuse a deleted maximum ID.
- `TEXT` — SQLite has dynamic typing but still stores strings as text.
- `NOT NULL` — the insert fails if the value is missing. The UI also validates before saving,
  so this is defense in depth.

### 3.4 CRUD explained

#### Create — `insertContact`

```java
ContentValues values = new ContentValues();
values.put(COLUMN_FULL_NAME, fullName);
values.put(COLUMN_PHONE, phone);
values.put(COLUMN_EMAIL, email);
return getWritableDatabase().insert(TABLE_CONTACTS, null, values);
```

`ContentValues` is a map of column → value. `_id` is omitted because `AUTOINCREMENT` supplies
it. `insert()` returns the new row ID, or `-1` on failure. `AddContactActivity` checks `-1` and
shows `save_failed` if the write did not happen.

The second argument (`null` here) is the *null column hack*: if `values` were completely empty,
SQLite would need a column name to insert `NULL` into. It does not matter for this app because
the form always supplies values.

#### Update — `updateContact`

```java
int rows = getWritableDatabase().update(
        TABLE_CONTACTS,
        values,
        COLUMN_ID + " = ?",
        new String[]{String.valueOf(contact.getId())});
return rows > 0;
```

This is `UPDATE contacts SET ... WHERE _id = ?`. The `?` placeholders are **bind parameters**.
The values are bound separately from the SQL text, which:

1. prevents SQL injection (input can never become SQL),
2. handles quoting and escaping automatically,
3. lets SQLite reuse the compiled statement.

The return value is the number of affected rows. Returning `rows > 0` lets the edit screen
distinguish a real update from "the row no longer exists" — for example, if it was deleted in
another window.

#### Delete — `deleteContact`

```java
int rows = getWritableDatabase().delete(
        TABLE_CONTACTS,
        COLUMN_ID + " = ?",
        new String[]{String.valueOf(contactId)});
return rows > 0;
```

Same pattern: parameterized `WHERE`, and the affected-row count is converted to a boolean. The
UI confirms before calling this, because deletes cannot be undone.

#### Read all — `getAllContacts`

```java
String orderBy = COLUMN_FULL_NAME + " COLLATE NOCASE ASC, " + COLUMN_ID + " ASC";

Cursor cursor = getReadableDatabase().query(
        TABLE_CONTACTS,   // FROM
        COLUMNS,          // SELECT columns
        null,             // WHERE
        null,             // WHERE args
        null,             // GROUP BY
        null,             // HAVING
        orderBy);         // ORDER BY
```

- `COLLATE NOCASE` makes the sort case-insensitive, so `alice` sorts before `Bob` rather than
  after it.
- The second sort key `_id` breaks ties when two contacts have the same name, keeping the order
  stable.
- `query()` builds the SQL safely. The `COLUMNS` projection means the code never relies on
  `SELECT *` column order.

#### Read one — `getContactById`

```java
Cursor cursor = getReadableDatabase().query(
        TABLE_CONTACTS, COLUMNS,
        COLUMN_ID + " = ?",
        new String[]{String.valueOf(contactId)},
        null, null, null);

try {
    if (cursor.moveToFirst()) {
        return readContact(cursor);
    }
} finally {
    cursor.close();
}
return null;
```

A primary-key lookup returns zero or one row. `moveToFirst()` returns `false` for an empty
result, so `null` is the natural "not found" signal. `ContactDetailActivity` and
`EditContactActivity` both handle `null` by showing `contact_not_found` and finishing.

### 3.5 Cursors explained

A `Cursor` is a pointer over a result set. It starts **before** the first row:

```java
while (cursor.moveToNext()) {   // advance; false when past the last row
    contacts.add(readContact(cursor));
}
```

Reading a column:

```java
cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)  // position by name
cursor.getString(position)                      // typed value
```

`getColumnIndexOrThrow` fails loudly if a column name is wrong. The alternative
(`getColumnIndex`) returns `-1`, which produces confusing bugs later.

**Always close cursors in `finally`.** An open cursor holds a window of rows; leaking enough of
them produces the classic `CursorWindow: unable to create new cursor` crash. The `finally`
block guarantees closure even if reading throws.

### 3.6 The model mapping

```java
private static Contact readContact(Cursor cursor) {
    return new Contact(
            cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
}
```

This is the boundary between SQLite and the rest of the app: rows become `Contact` objects, and
no other class needs to know about cursors. `Contact` is immutable (all fields `private final`,
no setters), which makes it safe to pass around and prevents accidental changes.

### 3.7 Inspecting the database from your PC

Start the emulator and open the app at least once, then:

**Option A — query with adb + sqlite3:**

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb shell "run-as com.example.contactmanagementsystem sqlite3 databases/contact_manager.db 'SELECT * FROM contacts;'"
```

**Option B — copy the file and open it in DB Browser for SQLite:**

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
cmd /c "`"$adb`" exec-out run-as com.example.contactmanagementsystem cat databases/contact_manager.db > contact_manager.db"
```

**Option C — Android Studio → App Inspection → Database Inspector** shows the table live while
the debug app runs and lets you execute SQL.

Note: `run-as` works because the debug build is debuggable. A release build's private database
is not readable this way.

### 3.8 Limitations worth knowing

- **Main-thread I/O** — the queries run on the UI thread. With a handful of contacts this is
  invisible; with thousands of rows it would jank. Production apps use a background thread,
  coroutines, or Room.
- **Destructive upgrade** — `onUpgrade` drops the table. Bumping the version erases user data.
  A real migration would use `ALTER TABLE ... ADD COLUMN` and copy data.
- **No paging or search** — `getAllContacts` loads everything. `LIMIT`/`OFFSET` or a search
  query would be the next step.
- **Backup** — the manifest opts in, so contacts may be included in Android's backup system.
  `backup_rules.xml` / `dataExtractionRules.xml` control what is included.

### Part 3 checkpoint

- [ ] Write the `CREATE TABLE` statement from memory.
- [ ] Explain the difference between `onCreate` and `onUpgrade`.
- [ ] Explain why `?` bind parameters are safer than string concatenation.
- [ ] Explain what `insert`, `update`, and `delete` return.
- [ ] Explain why cursors must be closed and how `finally` guarantees it.
- [ ] Explain the sort order produced by `COLLATE NOCASE` plus `_id`.

### Part 3 exercises

1. Add a `created_at TEXT` column. Bump `DATABASE_VERSION`, replace the destructive `onUpgrade`
   with `ALTER TABLE contacts ADD COLUMN created_at TEXT`, and insert a timestamp. Test both a
   fresh install and an upgrade from version 1.
2. Add `searchContacts(String query)` using a parameterized `LIKE` query and display the results
   in the list.
3. Add `countContacts()` returning `Cursor.getCount()` and show the total next to the toolbar
   title.
4. Export all contacts to a CSV file and explain why this must **not** run on the main thread.
5. Add a unique index on `email`. Decide what the UI should do when the insert fails, and
   explain why `insert()` returning `-1` alone is not enough information.

---

## Part 4: Validation and unit tests

### 4.1 The validator

`ContactValidator` is a `final` class with a private constructor and only static methods. It
has no Android dependencies, which is exactly what makes it unit-testable on a normal JVM.

```java
private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
private static final Pattern PHONE_CHARACTERS = Pattern.compile("[0-9+()\\-.\\s]+");
```

**Email rule explained:**
`^` start, one or more allowed local-part characters, `@`, one or more domain characters,
a literal dot, two or more letters for the TLD, `$` end. This catches the common mistakes
(`jane.example.com`, `jane@example`, spaces) while accepting `jane+contacts@example.co.uk`.
It is intentionally pragmatic, not the full RFC grammar.

**Phone rule explained:**

1. Trim the value; empty is invalid.
2. Every character must match digits, `+`, `(`, `)`, `-`, `.`, or whitespace.
3. Count the actual digits and require 7–15, the ITU-T E.164 range.

So `(02) 8888-777` passes, `call me` fails, and `123456` fails because it has only six digits.
The check is two-stage because valid phone formatting allows punctuation that must not count
toward the digit total.

**Name rule:** non-null and not blank after trimming. It deliberately allows any characters so
that names from any culture are accepted.

### 4.2 Where validation is triggered

`ContactFormActivity.submitForm()` clears previous errors, reads and trims each field, runs the
three validator methods, and sets `TextInputLayout` errors for the failures. It then focuses the
first invalid field and only calls the abstract `saveContact(...)` when all three pass. Because
both add and edit screens extend this class, the rules and the UI behavior exist in exactly one
place.

### 4.3 Unit tests

`ContactValidatorTest` uses JUnit 4's `org.junit.Test` and `assertTrue` / `assertFalse`. It runs
with `.\gradlew.bat testDebugUnitTest` on the development machine, no emulator required.

The four tests verify:

| Test | What it proves |
| --- | --- |
| `validContactFieldsAreAccepted` | Normal name, `+63 917 123 4567`, `jane@example.com` pass |
| `blankFieldsAreRejected` | Whitespace-only name, empty phone, blank email fail |
| `phoneNeedsSevenToFifteenDigits` | 6 digits fail, 16 fail, letters fail, formatted landline passes |
| `malformedEmailsAreRejected` | Missing `@`, missing TLD, inner space fail; `+` and multi-part TLD pass |

**Why this matters:** these are regression tests. If someone loosens the email regex to "fix" a
valid address, the malformed cases catch the regression. They also demonstrate the value of
keeping validation out of the Activity — you cannot easily unit-test a method that needs an
Activity context.

### Part 4 checkpoint

- [ ] Explain why `ContactValidator` is pure and static.
- [ ] Explain the two-stage phone validation.
- [ ] Explain the email regex piece by piece.
- [ ] Explain the difference between `testDebugUnitTest` and instrumented tests.

### Part 4 exercises

1. Add a test for `+1 (555) 123-4567` and for a 15-digit number, then make them pass.
2. Decide whether `jane@example.technology` should be valid and add a test either way.
3. Add a maximum length rule for names (for example 80 characters) with tests.

---

## Part 5: Architecture review

### 5.1 Responsibilities, briefly

| Concern | Class | Rule of thumb |
| --- | --- | --- |
| Screen lifecycle and navigation | Activities | Should not contain SQL |
| List presentation | `ContactAdapter` | Should not talk to the database |
| Persistence | `ContactDbHelper` | Should not know about views or toasts |
| Data shape | `Contact` | No Android dependencies |
| Rules | `ContactValidator` | Pure input → boolean |
| Navigation contract | `ContactIntents` | One source of truth for extras |

This is **separation of concerns**, not a full architecture pattern. There is no ViewModel,
repository, dependency injection, or reactive stream. For an app this size that is appropriate;
for a production app you would add those layers.

### 5.2 Call flow: adding a contact

```
FAB tap
  → ContactIntents.addContact()
  → AddContactActivity.onCreate()
  → user fills the form, taps Save
  → ContactFormActivity.submitForm()
  → ContactValidator.isValid*()
  → AddContactActivity.saveContact()
  → ContactDbHelper.insertContact()
  → SQLite INSERT
  → row ID returned; toast; finish()
  → MainActivity.onResume()
  → getAllContacts() → adapter.setContacts() → RecyclerView
```

### 5.3 Call flow: deleting a contact

```
Card menu / detail Delete
  → confirmation dialog
  → ContactDbHelper.deleteContact(id)
  → SQLite DELETE
  → rows > 0 ? toast + refresh : "could not delete"
```

On the detail screen, `finish()` returns to the dashboard, whose `onResume` refreshes. On the
dashboard, `refreshContacts()` runs directly.

### 5.4 Limitations and how you would evolve the design

- **No ViewModel** — data reloads on every `onResume`. A ViewModel + LiveData/Flow would cache
  the list and survive rotation.
- **No repository abstraction** — activities depend directly on `ContactDbHelper`. A repository
  interface would let you swap SQLite for Room or a remote API.
- **No background execution** — all DB calls are synchronous on the main thread.
- **No search/paging** — fine for a demo, not for 10,000 contacts.
- **Destructive migration** — acceptable for coursework, dangerous for real users.

### Part 5 checkpoint

- [ ] Explain the call flow for add, edit, and delete.
- [ ] Justify why the adapter does not open the database.
- [ ] Name three things you would change for a production app and why.

### Part 5 exercises

1. Draw the class diagram with arrows for "uses" and "implements".
2. Introduce a `ContactRepository` that wraps `ContactDbHelper`. Change the activities to
   depend on the repository. Explain what improved and what got more complex.
3. Add a simple in-memory cache in the repository and decide when it must be invalidated.

---

## Part 6: Build system and tooling

### 6.1 Gradle and the wrapper

Gradle is the build tool that compiles Java, processes resources, and packages the APK. The
project commits a **wrapper** (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`,
`gradle-wrapper.properties`) so everyone builds with the same Gradle version — no manual
install required.

`settings.gradle.kts` configures where dependencies come from:

- `google()` for AndroidX and Material,
- `mavenCentral()` for JUnit and other libraries,
- `RepositoriesMode.FAIL_ON_PROJECT_REPOS` prevents individual modules from adding their own
  repositories, keeping dependency sources consistent.

### 6.2 Version catalog

`gradle/libs.versions.toml` centralizes versions:

| Dependency | Version | Why it is used |
| --- | --- | --- |
| Android Gradle Plugin | 9.4.1 | Builds the Android app |
| AppCompat | 1.8.0 | Backward-compatible activities and themes |
| Material Components | 1.14.0 | Toolbar, buttons, text fields, dialogs, cards |
| RecyclerView | 1.4.0 | Efficient list rendering |
| ConstraintLayout | 2.2.2 | Flexible screen layouts |
| Activity KTX | 1.13.0 | `EdgeToEdge` helper |
| JUnit | 4.13.2 | Local unit tests |
| AndroidX Test / Espresso | 1.3.0 / 3.7.0 | Instrumented tests (template only) |

### 6.3 `app/build.gradle.kts`

- **`namespace` / `applicationId`** — `com.example.contactmanagementsystem` is both the Java
  package and the installed app identity.
- **`compileSdk 37`** — the API level used to compile.
- **`minSdk 28`** — the app runs on Android 9 (API 28) and newer, which enables modern APIs
  without legacy branches.
- **`targetSdk 37`** — the API level the app has been tested against; it opts into modern
  behavior requirements.
- **`versionCode` / `versionName`** — the numeric upgrade counter and the human-readable version.
- **Build types** — the release build enables optimization/shrinking for the selected packages;
  `app/src/main/keepRules/rules.keep` holds keep rules for code that reflection or the platform
  must still find.
- **`compileOptions`** — Java 11 source/target compatibility.
- **Dependencies** — the implementation and test dependencies listed above.

### 6.4 `local.properties`

This file contains the absolute path to your Android SDK (`sdk.dir=C:\...`). It is machine
specific, generated by Android Studio, and **excluded from Git**. That is why `gradlew.bat`
may fail on a fresh clone until Android Studio creates it (or `ANDROID_HOME` is set).

### 6.5 Common commands

```powershell
.\gradlew.bat assembleDebug        # build the debug APK
.\gradlew.bat testDebugUnitTest    # run local unit tests
.\gradlew.bat lint                 # static analysis
.\gradlew.bat installDebug         # build + install on a connected device
.\gradlew.bat clean                # delete build outputs
```

The APK appears at `app\build\outputs\apk\debug\app-debug.apk`.

### Part 6 checkpoint

- [ ] Explain what the Gradle wrapper is for.
- [ ] Explain `minSdk` vs `targetSdk` vs `compileSdk`.
- [ ] Explain why `local.properties` is not committed.
- [ ] Explain the purpose of the version catalog.

### Part 6 exercises

1. Change `versionName` and rebuild; confirm it in the APK metadata.
2. Build a release variant and explain why you cannot install it without signing.
3. Add a dependency through the version catalog instead of hard-coding a version.

---

## Part 7: Git and GitHub

### 7.1 What is tracked

The `.gitignore` excludes:

```
build/
.gradle/
.idea/
local.properties
```

**Why:** `build/` contains compiled output and the APK (large, regenerated on every build),
`.gradle/` is Gradle's local cache, `.idea/` holds your personal IDE layout and device settings,
and `local.properties` contains a machine-specific SDK path. Committing any of these creates
noise, merge conflicts, and broken builds for other people.

### 7.2 Daily workflow

```powershell
git status                 # what changed?
git add .                  # stage changes
git commit -m "Add search filter"
git push                   # upload to GitHub
```

Commit messages should describe **why**, not just what. Prefer `Fix cursor leak in
getAllContacts` over `update file`.

### 7.3 Branch and pull request flow

```powershell
git switch -c feature/search
# make changes, test
git add .
git commit -m "Add contact search by name"
git push -u origin feature/search
gh pr create --fill
```

A pull request lets you review the diff before merging. Even solo, it is good practice because
it keeps `main` stable and gives you a record of what changed.

### 7.4 The remote

```powershell
git remote -v
# origin  https://github.com/Jurex43/ContactManagementSystem.git
```

`origin` is the conventional name for the main remote. `git push -u origin main` sets the
upstream so later pushes can be just `git push`.

### Part 7 checkpoint

- [ ] Explain why build artifacts are ignored.
- [ ] Explain the difference between `git add`, `commit`, and `push`.
- [ ] Explain what a branch is and why `main` should stay deployable.

### Part 7 exercises

1. Create a `feature/export-csv` branch, implement the export exercise from Part 3, open a PR,
   and merge it.
2. Revert a commit with `git revert` and explain why it is safer than deleting history on a
   shared branch.

---

## Part 8: Defense and viva preparation

Fifteen high-probability questions with concise answers. Cover the answer, then say it out loud.

### Data and SQLite

**1. Why SQLite instead of `SharedPreferences`?**
`SharedPreferences` is a key-value store for a handful of settings. Contacts are many records
with multiple fields that must be queried, sorted, and updated individually. SQLite provides
rows, SQL, grouping, ordering, and atomic CRUD.

**2. What does `SQLiteOpenHelper` do?**
It manages database creation and versioning. Subclasses implement `onCreate` to define the
schema and `onUpgrade` to migrate it. The helper opens the file lazily and caches the connection.

**3. What is the difference between `onCreate` and `onUpgrade`?**
`onCreate` runs once when the database file is first created. `onUpgrade` runs when the stored
version is older than `DATABASE_VERSION`; in this app it drops and recreates the table, which
erases data.

**4. What is a `Cursor`?**
A pointer over the rows returned by a query. You advance with `moveToNext()`/`moveToFirst()`,
read typed values by column index, and must close it to release resources.

**5. What is `ContentValues`?**
A map of column names to values used by `insert()` and `update()`. It keeps values separate from
SQL text and lets the framework bind them safely.

**6. Why use `?` placeholders instead of concatenating strings?**
Bind parameters prevent SQL injection, handle escaping automatically, and allow statement reuse.
Concatenation with user input is the classic security bug.

**7. What do `insert`, `update`, and `delete` return?**
`insert` returns the new row ID or `-1` on failure. `update` and `delete` return the number of
affected rows, which the app converts to a boolean.

**8. What does `AUTOINCREMENT` guarantee?**
IDs increase monotonically and are never reused, even if the highest row is deleted. Without
it, SQLite can reuse the largest deleted ID.

**9. Why `COLLATE NOCASE`?**
It makes the `ORDER BY full_name` case-insensitive, so `alice` and `Bob` sort alphabetically
rather than by ASCII code. The `_id` tiebreaker keeps equal names in a stable order.

**10. Why close the database helper in `onDestroy`?**
To release the SQLite connection and file handles. Leaving it open leaks resources, and the
helper is cheap to recreate.

### Android and UI

**11. Why does the list refresh in `onResume`?**
Because data may change on another screen while the dashboard is stopped. `onResume` runs every
time the screen becomes interactive again, so the list is re-queried and stays correct.

**12. What is the difference between explicit and implicit intents?**
Explicit intents name the exact class (`new Intent(this, EditContactActivity.class)`). Implicit
intents name an action and let the system pick an app (`ACTION_DIAL`, `ACTION_SEND`). This app
only uses explicit intents.

**13. Why pass the contact ID in an Intent extra?**
The detail/edit screens should load the latest data from the database rather than receive a
copy that could be stale. The ID is the stable key; the extra defaults to `-1` so a missing ID is
detectable.

**14. What is a ViewHolder and why does it exist?**
It caches references to a row's views so `findViewById` runs once per created row instead of on
every bind. RecyclerView reuses these holders as rows scroll off screen.

**15. Why is the delete confirmation a dialog?**
Deleting is destructive and irreversible. A modal dialog forces an explicit choice and prevents
accidental taps. The adapter only forwards the request; the activity owns the dialog.

### Architecture and quality

**16. Why is all SQL in one class?**
Single responsibility: the UI asks for data in domain terms, and the helper is the only place
that knows the schema. Changing the schema or adding an index touches one file.

**17. Why is `Contact` immutable?**
Immutable objects are safe to pass between layers, cannot be changed accidentally by an adapter,
and are easy to reason about. Updates create a new object instead of mutating state.

**18. Why is validation in a separate class?**
It is pure logic with no Android dependencies, so it can be unit-tested quickly on the JVM and
reused by both the add and edit screens. Duplicating it in each Activity would drift out of sync.

**19. What happens to the data if you bump `DATABASE_VERSION`?**
`onUpgrade` drops the table and recreates it, so all contacts are lost. A production migration
would use `ALTER TABLE` and copy existing rows.

**20. What would you improve first, and why?**
Move database work off the main thread and add search. The first prevents jank on large lists;
the second is the most obvious missing user feature. A close third is replacing the destructive
migration with a real one.

### 8.1 Five-minute demo script

1. Open the app, point out the empty state and the contact count.
2. Add `Jane Dela Cruz` with `+63 917 123 4567` and `jane@example.com`. Show the toast.
3. Add `alice` to demonstrate case-insensitive sorting.
4. Tap a card, show the detail screen and the contact ID.
5. Edit the phone number, save, and show the detail screen refreshing via `onResume`.
6. Delete from the detail screen, show the confirmation dialog, confirm, and return to the list.
7. Run the adb query from Part 3.7 to show the rows in SQLite — proving the data is real.

---

## Part 9: Extension roadmap

Each idea includes the concept it teaches.

1. **Search** — add an `EditText`/`SearchView`; implement `searchContacts(String)` with
   `WHERE full_name LIKE ?`; update the adapter. Teaches parameterized queries and filtering.
2. **Room** — convert the table to an `@Entity`, the helper to a `@Dao`, and add a database
   class. Teaches compile-time SQL verification and migrations.
3. **ViewModel + LiveData/Flow** — move the list state out of the Activity. Teaches lifecycle-
   aware state and configuration changes.
4. **Paging** — load contacts in pages with `LIMIT`/`OFFSET` or Paging 3. Teaches large-data UI.
5. **Export/import CSV** — write to app storage, share with `FileProvider`. Teaches storage
   access and implicit intents.
6. **Instrumented tests** — test the add/edit/delete flows with Espresso. Teaches UI testing.
7. **CI** — add a GitHub Actions workflow that runs `testDebugUnitTest` and `lint` on every
   push. Teaches automation.
8. **Release build + GitHub Release** — sign the APK and attach it to a release. Teaches the
   Android signing pipeline.

---

## Appendix A: Seven-day study schedule

| Day | Focus | Read | Do | Checkpoint |
| --- | --- | --- | --- | --- |
| 1 | Orientation | Part 0 | Run the app; inspect the DB; draw the layer diagram | Explain the architecture |
| 2 | Android basics | Part 1 | Exercises 1–2 | Lifecycle + intents |
| 3 | UI and RecyclerView | Part 2 | Add search filter | Adapter + ViewHolder |
| 4 | SQLite CRUD | Part 3.1–3.6 | Write CRUD from memory | Schema + cursors |
| 5 | SQLite practice + validation | Part 3.7–3.8, Part 4 | Add `created_at`; add tests | Migration + regex |
| 6 | Architecture + build + Git | Parts 5–7 | Repository refactor; branch + PR | Call flows + Gradle |
| 7 | Rehearsal | Part 8 | Answers out loud; run the demo script twice | Full demo under 6 minutes |

---

## Appendix B: Command cheat sheet

### Build and test

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lint
.\gradlew.bat installDebug
.\gradlew.bat clean
```

### Device and database

```powershell
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.contactmanagementsystem/.MainActivity
adb shell "run-as com.example.contactmanagementsystem sqlite3 databases/contact_manager.db 'SELECT * FROM contacts;'"
adb logcat
```

### Git and GitHub

```powershell
git status
git log --oneline --graph --all
git add .
git commit -m "message"
git push
git switch -c feature/name
gh pr create --fill
gh repo view --web
```

---

## Appendix C: Glossary

| Term | Meaning |
| --- | --- |
| **Activity** | A single screen with a lifecycle, declared in the manifest |
| **Adapter** | Bridges a data list and a RecyclerView, creating and binding rows |
| **APK** | The installable Android package produced by the build |
| **Bind parameter** | A `?` placeholder in SQL whose value is supplied separately, preventing injection |
| **ContentValues** | Android's column → value map for inserts and updates |
| **CRUD** | Create, Read, Update, Delete — the four basic persistence operations |
| **Cursor** | A pointer over query results; must be closed |
| **Explicit intent** | An intent that names the target component class |
| **Gradle** | The build system that compiles and packages the app |
| **Implicit intent** | An intent that names an action and lets the system choose an app |
| **Intent** | The message object used to start activities or request actions |
| **Manifest** | XML file declaring the app's components, permissions, and theme |
| **minSdk / targetSdk / compileSdk** | Minimum supported API, tested API, and compile-time API levels |
| **Primary key** | The column that uniquely identifies each row (`_id` here) |
| **RecyclerView** | The widget that displays large, scrollable lists efficiently |
| **SQLite** | The embedded relational database engine bundled with Android |
| **`SQLiteOpenHelper`** | Android class that creates, opens, and versions a SQLite database |
| **ViewHolder** | A cached set of row views to avoid repeated `findViewById` calls |
| **Version catalog** | `libs.versions.toml`, the single place dependency versions are declared |

---

*This guide describes the app as of the current repository state. If you change the schema,
screens, or dependencies, update the matching section so the guide stays accurate.*
