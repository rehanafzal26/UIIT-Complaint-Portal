package com.example.appdevelopment.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "uiit_complaint_portal.db";
    private static final int DATABASE_VERSION = 4;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_GENDER = "gender";
    public static final String COLUMN_USER_ROLE = "role"; // "Student" or "Admin"

    // Complaints Table
    public static final String TABLE_COMPLAINTS = "complaints";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_COMPLAINT_USER_EMAIL = "user_email";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL, " +
                COLUMN_USER_GENDER + " TEXT NOT NULL, " +
                COLUMN_USER_ROLE + " TEXT NOT NULL" +
                ")";
        db.execSQL(createUsersTable);

        // Create Complaints table
        String createComplaintsTable = "CREATE TABLE " + TABLE_COMPLAINTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT NOT NULL, " +
                COLUMN_CATEGORY + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT NOT NULL, " +
                COLUMN_STATUS + " TEXT NOT NULL, " +
                COLUMN_PRIORITY + " TEXT NOT NULL, " +
                COLUMN_DATE + " TEXT NOT NULL, " +
                COLUMN_COMPLAINT_USER_EMAIL + " TEXT NOT NULL" +
                ")";
        db.execSQL(createComplaintsTable);

        // Seed Users only (Zero default complaints)
        seedInitialUsers(db);
    }

    private void seedInitialUsers(SQLiteDatabase db) {
        insertSeedUser(db, "Student User", "student@uiit.edu.pk", "password123", "Male", "Student");
        insertSeedUser(db, "System Administrator", "admin@uiit.edu.pk", "admin123", "Other", "Admin");
    }

    private void insertSeedUser(SQLiteDatabase db, String name, String email, String password, String gender, String role) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email.toLowerCase().trim());
        values.put(COLUMN_USER_PASSWORD, password);
        values.put(COLUMN_USER_GENDER, gender);
        values.put(COLUMN_USER_ROLE, role);
        db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
        onCreate(db);
    }

    // USER AUTHENTICATION & REGISTRATION
    public boolean checkUserExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                    COLUMN_USER_EMAIL + "=?", new String[]{email.toLowerCase().trim()},
                    null, null, null);
            return (cursor != null && cursor.getCount() > 0);
        } catch (Exception e) {
            Log.e(TAG, "Error checking user existence", e);
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public long registerUser(User user) {
        if (user == null || user.getEmail() == null || checkUserExists(user.getEmail())) {
            return -1; // Duplicate or invalid registration error
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail().toLowerCase().trim());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_GENDER, user.getGender());
        values.put(COLUMN_USER_ROLE, user.getRole());

        long id = db.insert(TABLE_USERS, null, values);
        if (id != -1) {
            user.setId((int) id);
        }
        return id;
    }

    public User authenticateUser(String email, String password, String role) {
        if (email == null || password == null || role == null) {
            return null;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, null,
                    COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=? AND " + COLUMN_USER_ROLE + "=?",
                    new String[]{email.toLowerCase().trim(), password, role},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                return parseUserFromCursor(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error authenticating user", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, null,
                    COLUMN_USER_EMAIL + "=?", new String[]{email.toLowerCase().trim()},
                    null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return parseUserFromCursor(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting user by email", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public List<User> getAllUsers(String searchQuery, String roleFilter) {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_USERS + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (roleFilter != null && !roleFilter.isEmpty() && !roleFilter.equalsIgnoreCase("All") && !roleFilter.equalsIgnoreCase("All Roles")) {
            query.append(" AND ").append(COLUMN_USER_ROLE).append(" = ?");
            args.add(roleFilter);
        }

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            query.append(" AND (").append(COLUMN_USER_NAME).append(" LIKE ? OR ")
                    .append(COLUMN_USER_EMAIL).append(" LIKE ? OR ")
                    .append(COLUMN_USER_ROLE).append(" LIKE ?)");
            String q = "%" + searchQuery.trim() + "%";
            args.add(q);
            args.add(q);
            args.add(q);
        }

        query.append(" ORDER BY ").append(COLUMN_USER_ID).append(" DESC");

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
            if (cursor.moveToFirst()) {
                do {
                    User u = parseUserFromCursor(cursor);
                    list.add(u);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching all users", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public int getUsersCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error counting users", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    public int deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_USERS, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    // COMPLAINTS OPERATIONS WITH ROLE FILTERING
    public long insertComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, complaint.getTitle());
        values.put(COLUMN_CATEGORY, complaint.getCategory());
        values.put(COLUMN_DESCRIPTION, complaint.getDescription());
        values.put(COLUMN_STATUS, complaint.getStatus());
        values.put(COLUMN_PRIORITY, complaint.getPriority());
        values.put(COLUMN_DATE, complaint.getDate());
        values.put(COLUMN_COMPLAINT_USER_EMAIL, complaint.getUserEmail().toLowerCase().trim());

        long id = db.insert(TABLE_COMPLAINTS, null, values);
        if (id != -1) {
            complaint.setId((int) id);
        }
        return id;
    }

    public List<Complaint> getComplaintsByUser(String email, String statusFilter, String searchQuery) {
        return getComplaintsFiltered(email, "Student", statusFilter, searchQuery);
    }

    public List<Complaint> getComplaintsFiltered(String email, String role, String statusFilter, String searchQuery) {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_COMPLAINTS + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (!"Admin".equalsIgnoreCase(role) && email != null && !email.isEmpty()) {
            query.append(" AND ").append(COLUMN_COMPLAINT_USER_EMAIL).append(" = ?");
            args.add(email.toLowerCase().trim());
        }

        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equalsIgnoreCase("All") && !statusFilter.equalsIgnoreCase("All Statuses")) {
            query.append(" AND ").append(COLUMN_STATUS).append(" = ?");
            args.add(statusFilter);
        }

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            query.append(" AND (").append(COLUMN_TITLE).append(" LIKE ? OR ")
                    .append(COLUMN_CATEGORY).append(" LIKE ? OR ")
                    .append(COLUMN_DESCRIPTION).append(" LIKE ? OR ")
                    .append(COLUMN_COMPLAINT_USER_EMAIL).append(" LIKE ?)");
            String q = "%" + searchQuery.trim() + "%";
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
        }

        query.append(" ORDER BY ").append(COLUMN_ID).append(" DESC");

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
            if (cursor.moveToFirst()) {
                do {
                    Complaint c = parseComplaintFromCursor(cursor);
                    list.add(c);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching complaints", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public Complaint getComplaintById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_COMPLAINTS, null, COLUMN_ID + "=?",
                    new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return parseComplaintFromCursor(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting complaint by ID", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public int updateComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, complaint.getTitle());
        values.put(COLUMN_CATEGORY, complaint.getCategory());
        values.put(COLUMN_DESCRIPTION, complaint.getDescription());
        values.put(COLUMN_STATUS, complaint.getStatus());
        values.put(COLUMN_PRIORITY, complaint.getPriority());
        values.put(COLUMN_DATE, complaint.getDate());
        values.put(COLUMN_COMPLAINT_USER_EMAIL, complaint.getUserEmail().toLowerCase().trim());

        return db.update(TABLE_COMPLAINTS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(complaint.getId())});
    }

    public int updateComplaintStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        return db.update(TABLE_COMPLAINTS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteComplaint(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_COMPLAINTS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // COUNTS BY ROLE
    public int getTotalCount(String email, String role) {
        return getCountForRole(email, role, null);
    }

    public int getPendingCount(String email, String role) {
        return getCountForRole(email, role, "Pending");
    }

    public int getResolvedCount(String email, String role) {
        return getCountForRole(email, role, "Resolved");
    }

    public int getInProgressCount(String email, String role) {
        return getCountForRole(email, role, "In Progress");
    }

    public int getTotalCount(String email) {
        return getTotalCount(email, "Student");
    }

    public int getPendingCount(String email) {
        return getPendingCount(email, "Student");
    }

    public int getResolvedCount(String email) {
        return getResolvedCount(email, "Student");
    }

    private int getCountForRole(String email, String role, String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM " + TABLE_COMPLAINTS + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (!"Admin".equalsIgnoreCase(role) && email != null && !email.isEmpty()) {
            sql.append(" AND ").append(COLUMN_COMPLAINT_USER_EMAIL).append(" = ?");
            args.add(email.toLowerCase().trim());
        }

        if (status != null && !status.isEmpty()) {
            sql.append(" AND ").append(COLUMN_STATUS).append(" = ?");
            args.add(status);
        }

        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error counting complaints", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    public void clearAllComplaints(String email, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        if ("Admin".equalsIgnoreCase(role)) {
            db.delete(TABLE_COMPLAINTS, null, null);
        } else {
            db.delete(TABLE_COMPLAINTS, COLUMN_COMPLAINT_USER_EMAIL + "=?", new String[]{email.toLowerCase().trim()});
        }
    }

    public void clearAllComplaints(String email) {
        clearAllComplaints(email, "Student");
    }

    private User parseUserFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));
        String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL));
        String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
        String gender = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_GENDER));
        String role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE));
        return new User(id, name, email, password, gender, role);
    }

    private Complaint parseComplaintFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));
        String priority = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLAINT_USER_EMAIL));

        return new Complaint(id, title, category, description, status, priority, date, email);
    }
}
