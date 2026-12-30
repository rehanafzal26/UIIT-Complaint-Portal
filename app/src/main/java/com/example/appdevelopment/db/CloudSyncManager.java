package com.example.appdevelopment.db;

import android.content.Context;
import android.util.Log;

import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.model.User;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudSyncManager {

    private static final String TAG = "CloudSyncManager";
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_COMPLAINTS = "complaints";

    public interface SyncCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private static CloudSyncManager instance;
    private FirebaseFirestore db;

    public static synchronized CloudSyncManager getInstance() {
        if (instance == null) {
            instance = new CloudSyncManager();
        }
        return instance;
    }

    private CloudSyncManager() {
        try {
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize FirebaseFirestore", e);
        }
    }

    // USER SYNC METHODS
    public void registerUserOnCloud(User user, SyncCallback<Boolean> callback) {
        if (db == null || user == null || user.getEmail() == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }

        String docId = user.getEmail().toLowerCase().trim();
        Map<String, Object> map = new HashMap<>();
        map.put("name", user.getName());
        map.put("email", docId);
        map.put("password", user.getPassword());
        map.put("gender", user.getGender());
        map.put("role", user.getRole());
        map.put("updatedAt", System.currentTimeMillis());

        db.collection(COLLECTION_USERS)
                .document(docId)
                .set(map)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User registered successfully on Cloud Firestore: " + docId);
                    if (callback != null) callback.onSuccess(true);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error registering user on Cloud Firestore", e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void syncUserFromCloud(Context context, String email, SyncCallback<User> callback) {
        if (db == null || email == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }

        String docId = email.toLowerCase().trim();
        db.collection(COLLECTION_USERS)
                .document(docId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        User user = parseUserFromDoc(doc);
                        // Save to local SQLite database cache
                        DatabaseHelper.getInstance(context).registerUser(user);
                        if (callback != null) callback.onSuccess(user);
                    } else {
                        if (callback != null) callback.onSuccess(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching user from Firestore", e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void syncAllUsersFromCloud(Context context, SyncCallback<List<User>> callback) {
        if (db == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }

        db.collection(COLLECTION_USERS)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<User> list = new ArrayList<>();
                    DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);
                    if (querySnapshot != null) {
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            User user = parseUserFromDoc(doc);
                            list.add(user);
                            // Cache each cloud user into local SQLite DB
                            dbHelper.registerUser(user);
                        }
                    }
                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching all users from Firestore", e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    // COMPLAINTS SYNC METHODS
    public void submitComplaintToCloud(Complaint complaint, SyncCallback<Boolean> callback) {
        if (db == null || complaint == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }

        String docId = String.valueOf(System.currentTimeMillis());
        Map<String, Object> map = new HashMap<>();
        map.put("title", complaint.getTitle());
        map.put("category", complaint.getCategory());
        map.put("description", complaint.getDescription());
        map.put("status", complaint.getStatus());
        map.put("priority", complaint.getPriority());
        map.put("date", complaint.getDate());
        map.put("userEmail", complaint.getUserEmail().toLowerCase().trim());
        map.put("timestamp", System.currentTimeMillis());

        db.collection(COLLECTION_COMPLAINTS)
                .document(docId)
                .set(map)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Complaint submitted to Firestore");
                    if (callback != null) callback.onSuccess(true);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error submitting complaint to Firestore", e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void syncComplaintsFromCloud(Context context, SyncCallback<List<Complaint>> callback) {
        if (db == null) {
            if (callback != null) callback.onError("Database not initialized");
            return;
        }

        db.collection(COLLECTION_COMPLAINTS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Complaint> list = new ArrayList<>();
                    DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);
                    if (querySnapshot != null) {
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            Complaint c = parseComplaintFromDoc(doc);
                            list.add(c);
                            dbHelper.insertComplaint(c);
                        }
                    }
                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error syncing complaints from Firestore", e);
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    private User parseUserFromDoc(DocumentSnapshot doc) {
        String name = doc.getString("name");
        String email = doc.getString("email");
        String password = doc.getString("password");
        String gender = doc.getString("gender");
        String role = doc.getString("role");
        return new User(name != null ? name : "", email != null ? email : "",
                password != null ? password : "", gender != null ? gender : "",
                role != null ? role : "Student");
    }

    private Complaint parseComplaintFromDoc(DocumentSnapshot doc) {
        String title = doc.getString("title");
        String category = doc.getString("category");
        String description = doc.getString("description");
        String status = doc.getString("status");
        String priority = doc.getString("priority");
        String date = doc.getString("date");
        String userEmail = doc.getString("userEmail");

        return new Complaint(
                title != null ? title : "",
                category != null ? category : "",
                description != null ? description : "",
                status != null ? status : "Pending",
                priority != null ? priority : "Medium",
                date != null ? date : "",
                userEmail != null ? userEmail : ""
        );
    }
}
