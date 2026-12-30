# UIIT Complaint Portal (Assignment 3 - Java + XML)

Android application for Mobile App Development extending Assignment 2 by integrating Data Storage (SQLite + Firebase Firestore Cloud Database + File I/O), Custom & Default Adapters, Toolbar Options & Item Context Menus, Bottom Navigation with Fragments, Database-backed Role Authentication (Student vs. Admin), and Cross-Device Admin Registered Users Management.

---

## 🌐 Cross-Device Cloud Synchronization (Firebase Firestore)
- **Cloud Database Integration (`CloudSyncManager.java`)**:
  - Connects to **Firebase Firestore Cloud Database** (`users` and `complaints` collections).
- **Multi-Device Registration Sync**:
  - When a user registers on **Device A**, their account is saved locally to SQLite AND uploaded to Firebase Firestore Cloud Database.
  - When Admin or Student logs in or views registered users on **Device B**, the app queries Firebase Firestore Cloud Database, synchronizes the account to Device B's local SQLite DB, and displays it in real-time.
- **Multi-Device Complaints Sync**:
  - Submitted complaints are pushed to Cloud Firestore and synced across all student and admin devices.

---

## 👥 Admin Portal Registered Users Management
- **Registered Users Viewer (`UsersActivity.java`)**: Dedicated screen in the Admin Portal listing all registered accounts across all devices.
- **Custom User Adapter (`UserAdapter.java`)**: Custom `RecyclerView.Adapter` displaying user name, email, role badge ("Student" vs. "Admin"), gender, and database ID.
- **Search & Filter**: Live `SearchView` filtering by name/email/role, and a Role Spinner filter (All Roles, Student, Admin).
- **User Actions**: Tap to view complete user profile dialog or long-press to remove user accounts from the database.
- **Admin Access Points**: Accessible directly via the **Admin Home Dashboard** card ("View Registered Users") and **Admin Profile** ("View All Registered Users").

---

## 🔒 Professional Authentication & User Management

### 1. Mandatory Database Registration & Validation
- **Database Registration Check**: Registration (`RegisterActivity`) inserts user accounts into SQLite & Firebase Firestore (`User.java`) and validates against duplicate email registrations.
- **Login Validation**: On Login (`LoginActivity`), credentials (Email, Password, AND Role) are validated against registered users in SQLite and Cloud Firestore (`DatabaseHelper.authenticateUser`). Unregistered emails or mismatched roles are rejected with clear user feedback.

### 2. Dual Role Selection (Student vs. Admin)
- **Student Role**:
  - Personal complaints overview, personal complaint submission, editing/deleting own pending tickets, and exporting personal records to JSON file.
- **Admin Role**:
  - Institution-wide dashboard overview (total complaints submitted across all students).
  - Ability to view, search, filter, and change status (Pending ➔ In Progress ➔ Resolved) for all tickets across the entire institution.
  - Access to the Registered Users management screen (`UsersActivity`).

### 🔑 Pre-seeded Test Accounts
- **Default Student**: `student@uiit.edu.pk` | Password: `password123` | Role: **Student**
- **Default Admin**: `admin@uiit.edu.pk` | Password: `admin123` | Role: **Admin**

---

## 🚀 Key Features Implemented

### 1. Adapters Implementation
- **Custom Adapters**:
  - `ComplaintAdapter`: Displays complaints with dynamic status badges, category tags, priority chips, timestamps, and context menu triggers.
  - `UserAdapter`: Displays registered users with role chips, gender indicators, avatar icons, and account IDs.
- **Default Adapters (`ArrayAdapter`)**: Used for Spinners across the app:
  - Category selection dropdown (Academic, IT & Lab, Facilities, Administrative, Library, Other).
  - Priority selection dropdown (Low, Medium, High).
  - Status filter dropdown (All Statuses, Pending, In Progress, Resolved).
  - User Role filter dropdown (All Roles, Student, Admin).

### 2. Data Source Integration
- **Cloud Database (Firebase Firestore)**: `CloudSyncManager` real-time multi-device cloud synchronization.
- **Internal Data Source (SQLite Database)**: `DatabaseHelper` (`SQLiteOpenHelper`) providing full CRUD operations & user authentication.
- **External Data Source (File Storage / JSON I/O)**: `FileManager` enables exporting complaints to local JSON file (`complaints_export.json`) and importing records back into SQLite.

### 3. Menus Implementation
- **Options Menu (`menu_complaints_toolbar.xml`)**: Located in the main Toolbar with items:
  - Live Search (`SearchView`) for title/category/description/student email/user name search.
  - Refresh / Reset Filters action.
  - Export to JSON File action.
- **Context / Popup Menu (`menu_complaint_item_context.xml`)**: Popup menu triggered on each card offering options to:
  - Edit Complaint
  - Mark as Resolved / Mark as In Progress
  - Delete Complaint

### 4. Navigation Components & Architecture
- **Bottom Navigation (`BottomNavigationView`)**: Switches seamlessly between 4 main Fragment sections inside `LandingActivity`:
  - 🏠 **Home Fragment**: Overview dashboard with real-time stats (Total, Pending, Resolved), quick action cards, Admin Registered Users card, and recent complaints list.
  - 📋 **Complaints Fragment**: Full complaints list view with RecyclerView, status spinner filter, toolbar search, options menu, and popup item menu.
  - ➕ **Submit Fragment**: Ticket submission form with Category/Priority spinners, description field, input validation, and instant database insert.
  - 👤 **Profile Fragment**: User profile card with Role badge, Admin Registered Users button, database counters, file export/import actions, database reset, and logout handler.

---

## 🛠️ How to Run
1. Open the project folder in Android Studio.
2. Sync Gradle dependencies.
3. Build & Run on an Android Emulator or Physical Device (API 24+).
4. Select **Student** or **Admin** role on the Login screen and sign in with the pre-seeded credentials or register a new account!
