# CS 360 Project Three – Inventory App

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


## Browse the implementation

- [MainActivity.java](app/src/main/java/com/example/invnetoryapp/MainActivity.java): account creation and login.
- [InventoryDatabase.java](app/src/main/java/com/example/invnetoryapp/InventoryDatabase.java): SQLite schema and queries.
- [InventoryControl.java](app/src/main/java/com/example/invnetoryapp/InventoryControl.java): list, selection, deletion, and SMS permission.
- [UpdateAndEdit.java](app/src/main/java/com/example/invnetoryapp/UpdateAndEdit.java): Add/Edit form and low-stock SMS attempt.
- [InventoryService.java](app/src/main/java/com/example/invnetoryapp/InventoryService.java): model and list service.
- [PasswordHelper.java](app/src/main/java/com/example/invnetoryapp/PasswordHelper.java): password hashing and comparison.
- [Layout XML](app/src/main/res/layout): screens and inventory rows.

## Open the project

1. Download through **Code > Download ZIP** and extract, or clone the repository.
2. Open the repository folder in Android Studio; it contains `settings.gradle.kts` and `app`.
3. Sync the original Gradle configuration and install the SDK requested by `app/build.gradle`. Configure your own local SDK path.
4. Run on a compatible emulator or test device. The original project declares minimum API 34 and compile/target API 37; build tool versions were preserved.
5. Create an account, sign in, and try adding, selecting/editing, and deleting inventory.

The SMS destination `5556` is an emulator test value. This is a coursework demonstration.

`CS360ProjectThree.zip` is the corrected, cleaned download. Build folders, IDE settings, and machine-specific `local.properties` are excluded. Java and layout XML were preserved. An Android build has not been revalidated during this organization update.
