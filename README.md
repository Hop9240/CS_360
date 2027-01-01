# Android Inventory Manager

**Java · Android Studio · XML · SQLite · RecyclerView**  
CS 360 coursework project | Howon Pottinger

An Android application for creating an account, signing in, and managing inventory stored on the device. My manufacturing experience shaped the goal: make an item's name, material ID, and quantity easy to find during a busy shift.

## What the application does

- Creates local user accounts and checks credentials before opening inventory.
- Stores inventory and account records in SQLite through a dedicated database helper.
- Lists materials with a RecyclerView, adapter, and ViewHolder.
- Adds, edits, and deletes inventory records using the database row ID.
- Reuses one form for Add and Edit by passing an optional row ID through an Intent.
- Reloads saved inventory in `onResume()` after returning from the form.
- Runs database work on background threads and updates the display with `runOnUiThread()`.
- Requests SMS permission and attempts a low-stock message when a saved quantity is below 400.

## Start reviewing here

| Area | Implementation | Skills demonstrated |
|---|---|---|
| Accounts and login | [MainActivity.java](app/src/main/java/com/example/invnetoryapp/MainActivity.java) | Event listeners, account validation, navigation, background work |
| Persistent storage | [InventoryDatabase.java](app/src/main/java/com/example/invnetoryapp/InventoryDatabase.java) | SQLiteOpenHelper, SQL, ContentValues, Cursor, CRUD, schema versioning |
| Inventory list | [InventoryControl.java](app/src/main/java/com/example/invnetoryapp/InventoryControl.java) | RecyclerView, adapter/ViewHolder, selection, lifecycle refresh, permissions |
| Shared Add/Edit screen | [UpdateAndEdit.java](app/src/main/java/com/example/invnetoryapp/UpdateAndEdit.java) | Intent extras, record identity, database writes, low-stock SMS attempt |
| Data model | [InventoryService.java](app/src/main/java/com/example/invnetoryapp/InventoryService.java) | Java objects and ArrayList-backed display state |
| Password storage | [PasswordHelper.java](app/src/main/java/com/example/invnetoryapp/PasswordHelper.java) | Salted PBKDF2 password hashing and hash comparison |
| User interface | [Layout XML](app/src/main/res/layout) | XML layouts, widgets, constraints and repeated inventory rows |

## Data model

| Table | Fields | Purpose |
|---|---|---|
| `inventory` | `_id`, `name`, `materialId`, `quantity` | A database identity separate from the material number shown to the user |
| `users` | `userName`, `password_hash` | Local accounts with password hashes |

## Try a complete workflow

1. Open the project in Android Studio and run it on a compatible emulator or test device.
2. Enter a username and password, choose **Create Login**, then sign in.
3. Add an item with a name, material ID, and numeric quantity such as 500.
4. Select its row and choose **Edit**. Save a different quantity and confirm the list refreshes.
5. Delete the item and confirm it is removed from the list.
6. Separately test SMS permission denial and approval. SMS uses the emulator destination `5556`; it is not configured for a business recipient.

## Build and environment

Clone the repository or use **Code > Download ZIP**, extract it, and open the folder containing `settings.gradle.kts` in Android Studio. Sync Gradle and configure the local Android SDK. The original configuration declares minimum API 34 and compile/target API 37; the tool versions are recorded in [app/build.gradle](app/build.gradle), [libs.versions.toml](gradle/libs.versions.toml), and the [Gradle wrapper](gradle/wrapper/gradle-wrapper.properties).

[CS360ProjectThree.zip](CS360ProjectThree.zip) is a separate cleaned project download. Generated build output, IDE settings, and machine-specific SDK paths are excluded.

## Project scope and testing

This is a local coursework application, separate from my newer independent inventory project. Its completed workflows were manually exercised in the Android emulator during the course. The included automated test files are starter examples, not a comprehensive application test suite. This documentation update did not rerun the Android build.

Future improvements include stronger numeric input validation, clearer selected-row feedback, and configurable alert recipients. Admin/Employee roles and lot-usage reporting are not features of this coursework version.

<details>
<summary>Course reflection: design, development and lessons learned</summary>

## App goals and user needs

I built an Android app in Java to help users track materials
in stock. Users can create an account, sign in, and add, edit,
or delete inventory items. My work as a pasteurizer helped me
understand why users need to see the material name, ID, and
amount quickly during a busy shift.

## Screens and user-centered design

The login screen has both Login and Create Login buttons.
After signing in, users see the Manage Inventory screen.
Each row shows the material name, ID, and amount together
so users can scan the list and find what they need. Each row
has a Delete button. To edit an item, users select its row
and tap Edit. Add and Edit open the same Add/Update form.

The app also lets users enable text messages. When a save
leaves an item below 400 units and SMS permission is granted,
the app attempts to send a low-stock alert.

## Development approach

I used my Project Two UI design as the starting point. I
worked through login and account creation, then connected
the inventory screen to SQLite and built the Add, Edit, and
Delete actions. For future projects, I'll sketch the screens
and write down what should happen after each button press so
I can build and test one action at a time.

## Testing

I used the Android emulator to create an account and test
signing in. An incorrect login initially caused the app to
crash. After I fixed it, the app displayed an error message
and kept the user on the login screen. I also tested adding,
editing, and deleting inventory items. Checking the list
after each action helped me verify that the saved changes
appeared on the screen.

## Challenge I solved

I reused one form and one Save button for adding and editing
items. When the user selects a row and taps Edit, the app
passes that item's database row ID to the form. Save uses
that ID to update the selected record. When the user opens
the form through Add, Save creates a new record.

## Strongest component

I was most successful at connecting the inventory list to
SQLite. The list shows the material ID that users recognize,
and the app uses a separate database row ID to edit or delete
the right record. The list reloads from SQLite when the user
returns from the Add/Update form, so the screen reflects
what was saved.

</details>
