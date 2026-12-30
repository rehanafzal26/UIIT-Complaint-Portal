# UIIT Complaint Portal

An Android application for managing university student complaints, helpdesk support, and administrative ticket workflows. Built using Java, XML, SQLite, Firebase/REST Cloud Sync, and Material Design components.

---

## 🌟 Key Application Features

### 1. Dual Role Authentication (Student vs. Admin)
- **Database-Backed Sign Up & Login**: Verifies credentials against local SQLite storage and Cloud Sync REST APIs. Prevents duplicate registrations or unauthorized sign-ins.
- **Student Portal**:
  - Personal complaint dashboard with real-time statistics (Total, Pending, Resolved).
  - Ticket submission form with category selection, priority indicators, and multi-line descriptions.
  - Ticket management (view, edit, delete pending complaints, export/import data).
- **Admin Portal**:
  - Institution-wide complaints dashboard monitoring all student tickets across campus.
  - Status management (update ticket status to Pending, In Progress, or Resolved).
  - Registered Users Viewer (`UsersActivity` / `UsersFragment`) to inspect and manage all student and admin accounts.
  - Specialized Admin Bottom Navigation (Home, Complaints, Users, Profile).

### 2. Multi-Layer Data Storage & Offline Persistence
- **Local SQLite Database (`DatabaseHelper.java`)**: Provides offline data storage and CRUD operations for users and complaints.
- **SharedPreferences Session Manager (`AppPreferences.java`)**: Handles "Remember Me" auto-login sessions, theme preferences, and sync timestamps.
- **Cloud REST Sync Engine (`CloudNetworkSyncEngine.java`)**: Synchronizes registration and complaint data across devices via REST APIs.
- **File Export & Import (`FileManager.java`)**: Exports records to local JSON files (`complaints_export.json`) for manual backup and transfer.

### 3. Web Services & Postman Testing Suite
- **REST Web Services (`WebServicesManager.java`)**: Executes asynchronous HTTP `GET` and `POST` network requests on background threads.
- **Postman Test Collection**: Complete Postman API testing guide included in [`POSTMAN_TESTING_GUIDE.md`](file:///C:/Users/Rehan%20Afzal/AndroidStudioProjects/AppDevelopment/POSTMAN_TESTING_GUIDE.md) featuring pre-built API requests, JSON payloads, response assertions, and runner setup.

### 4. Embedded University Mini-Browser
- **Custom WebView Activity (`PortalWebViewActivity.java`)**: In-app browser allowing students and administrators to access university portals and web helpdesks without leaving the app.
- Includes URL address bar, real-time loading progress bar (`WebChromeClient`), navigation controls (Back, Forward, Refresh, Home, External Browser), and hardware back button web history support.

---

## 🔑 Default System Credentials

| User Role | Email | Password | Access Privileges |
|---|---|---|---|
| **Student** | `student@uiit.edu.pk` | `password123` | Submit & manage personal complaints |
| **System Admin** | `admin@uiit.edu.pk` | `admin123` | Institution-wide complaints & user management |

---

## 🛠️ Installation & Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/UIIT-Complaint-Portal.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle project files (`Build ➔ Clean Project ➔ Rebuild Project`).
4. Run on an Android Emulator or Physical Device running **Android 7.0 (API 24)** or higher.
