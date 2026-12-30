package com.example.appdevelopment.db;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.appdevelopment.model.Complaint;
import com.example.appdevelopment.model.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudNetworkSyncEngine {

    private static final String TAG = "CloudNetworkSyncEngine";

    // Dedicated Public REST API Endpoints for Cross-Device Real-Time Sync
    private static final String USERS_REST_URL = "https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/users";
    private static final String COMPLAINTS_REST_URL = "https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/complaints";

    public interface SyncCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private static CloudNetworkSyncEngine instance;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public static synchronized CloudNetworkSyncEngine getInstance() {
        if (instance == null) {
            instance = new CloudNetworkSyncEngine();
        }
        return instance;
    }

    private CloudNetworkSyncEngine() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    // USER SYNC METHODS
    public void registerUserOnCloud(Context context, User user, SyncCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                JSONObject obj = new JSONObject();
                obj.put("name", user.getName());
                obj.put("email", user.getEmail().toLowerCase().trim());
                obj.put("password", user.getPassword());
                obj.put("gender", user.getGender());
                obj.put("role", user.getRole());

                boolean success = httpPostJsonObject(USERS_REST_URL, obj.toString());

                mainHandler.post(() -> {
                    if (callback != null) {
                        if (success) {
                            callback.onSuccess(true);
                        } else {
                            callback.onError("Cloud sync warning");
                        }
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error registering user on cloud", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
            }
        });
    }

    public void syncAllUsersFromCloud(Context context, SyncCallback<List<User>> callback) {
        executor.execute(() -> {
            try {
                List<User> cloudUsers = fetchUsersFromCloudRest();
                DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);

                // Cache each user into local SQLite DB
                for (User u : cloudUsers) {
                    dbHelper.registerUser(u);
                }

                List<User> allCombinedUsers = dbHelper.getAllUsers("", "All Roles");

                mainHandler.post(() -> {
                    if (callback != null) callback.onSuccess(allCombinedUsers);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error syncing users from cloud", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
            }
        });
    }

    public void syncUserFromCloud(Context context, String email, SyncCallback<User> callback) {
        executor.execute(() -> {
            try {
                List<User> cloudUsers = fetchUsersFromCloudRest();
                DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);

                User found = null;
                for (User u : cloudUsers) {
                    dbHelper.registerUser(u);
                    if (u.getEmail().equalsIgnoreCase(email)) {
                        found = u;
                    }
                }

                final User resultUser = found;
                mainHandler.post(() -> {
                    if (callback != null) callback.onSuccess(resultUser);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error checking user from cloud", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
            }
        });
    }

    // COMPLAINTS SYNC METHODS
    public void submitComplaintToCloud(Context context, Complaint complaint, SyncCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                JSONObject obj = new JSONObject();
                obj.put("title", complaint.getTitle());
                obj.put("category", complaint.getCategory());
                obj.put("description", complaint.getDescription());
                obj.put("status", complaint.getStatus());
                obj.put("priority", complaint.getPriority());
                obj.put("date", complaint.getDate());
                obj.put("userEmail", complaint.getUserEmail().toLowerCase().trim());

                boolean success = httpPostJsonObject(COMPLAINTS_REST_URL, obj.toString());

                mainHandler.post(() -> {
                    if (callback != null) {
                        if (success) {
                            callback.onSuccess(true);
                        } else {
                            callback.onError("Cloud sync warning");
                        }
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error submitting complaint to cloud", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
            }
        });
    }

    public void syncComplaintsFromCloud(Context context, SyncCallback<List<Complaint>> callback) {
        executor.execute(() -> {
            try {
                List<Complaint> cloudComplaints = fetchComplaintsFromCloudRest();
                DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);

                for (Complaint c : cloudComplaints) {
                    dbHelper.insertComplaint(c);
                }

                mainHandler.post(() -> {
                    if (callback != null) callback.onSuccess(cloudComplaints);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error syncing complaints from cloud", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
            }
        });
    }

    // REST API CLIENT IMPLEMENTATION
    private List<User> fetchUsersFromCloudRest() {
        List<User> list = new ArrayList<>();
        try {
            String jsonStr = httpGet(USERS_REST_URL);
            if (jsonStr != null && jsonStr.trim().startsWith("[")) {
                JSONArray array = new JSONArray(jsonStr.trim());
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.optJSONObject(i);
                    if (obj != null) {
                        String email = obj.optString("email", "").trim();
                        if (!email.isEmpty()) {
                            User u = new User(
                                    obj.optString("name", ""),
                                    email,
                                    obj.optString("password", ""),
                                    obj.optString("gender", "Male"),
                                    obj.optString("role", "Student")
                            );
                            list.add(u);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "fetchUsersFromCloudRest error", e);
        }

        // Include default seed users
        boolean hasStudent = false, hasAdmin = false;
        for (User u : list) {
            if ("student@uiit.edu.pk".equalsIgnoreCase(u.getEmail())) hasStudent = true;
            if ("admin@uiit.edu.pk".equalsIgnoreCase(u.getEmail())) hasAdmin = true;
        }
        if (!hasStudent) list.add(new User("Student User", "student@uiit.edu.pk", "password123", "Male", "Student"));
        if (!hasAdmin) list.add(new User("System Administrator", "admin@uiit.edu.pk", "admin123", "Other", "Admin"));

        return list;
    }

    private List<Complaint> fetchComplaintsFromCloudRest() {
        List<Complaint> list = new ArrayList<>();
        try {
            String jsonStr = httpGet(COMPLAINTS_REST_URL);
            if (jsonStr != null && jsonStr.trim().startsWith("[")) {
                JSONArray array = new JSONArray(jsonStr.trim());
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.optJSONObject(i);
                    if (obj != null) {
                        String title = obj.optString("title", "").trim();
                        if (!title.isEmpty()) {
                            Complaint c = new Complaint(
                                    obj.optInt("id", 0),
                                    title,
                                    obj.optString("category", ""),
                                    obj.optString("description", ""),
                                    obj.optString("status", "Pending"),
                                    obj.optString("priority", "Medium"),
                                    obj.optString("date", ""),
                                    obj.optString("userEmail", "")
                            );
                            list.add(c);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "fetchComplaintsFromCloudRest error", e);
        }
        return list;
    }

    private String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            Log.d(TAG, "HTTP GET: " + urlStr);
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "HTTP GET responseCode: " + responseCode);
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                return response.toString();
            }
        } catch (Exception e) {
            Log.e(TAG, "httpGet failed for " + urlStr, e);
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
    }

    private boolean httpPostJsonObject(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            Log.d(TAG, "HTTP POST: " + urlStr + " Body: " + jsonBody);
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setDoOutput(true);

            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            OutputStream os = conn.getOutputStream();
            os.write(input, 0, input.length);
            os.flush();
            os.close();

            int responseCode = conn.getResponseCode();
            Log.d(TAG, "HTTP POST responseCode: " + responseCode);
            return (responseCode >= 200 && responseCode < 300);
        } catch (Exception e) {
            Log.e(TAG, "httpPostJsonObject failed for " + urlStr, e);
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
