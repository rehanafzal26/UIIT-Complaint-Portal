package com.example.appdevelopment.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPreferences {

    private static final String PREF_NAME = "uiit_portal_preferences";

    // Keys
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    private static AppPreferences instance;

    public static synchronized AppPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new AppPreferences(context.getApplicationContext());
        }
        return instance;
    }

    private AppPreferences(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // USER SESSION MANAGEMENT
    public void saveUserSession(String email, String role, String name, boolean rememberMe) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, email != null ? email.toLowerCase().trim() : "");
        editor.putString(KEY_USER_ROLE, role != null ? role : "Student");
        editor.putString(KEY_USER_NAME, name != null ? name : "");
        editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false) && pref.getBoolean(KEY_REMEMBER_ME, false);
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "student@uiit.edu.pk");
    }

    public String getUserRole() {
        return pref.getString(KEY_USER_ROLE, "Student");
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, "Student User");
    }

    public boolean isRememberMe() {
        return pref.getBoolean(KEY_REMEMBER_ME, false);
    }

    public void clearSession() {
        editor.remove(KEY_IS_LOGGED_IN);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_ROLE);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_REMEMBER_ME);
        editor.apply();
    }

    // APP SETTINGS PREFERENCES
    public void setDarkMode(boolean enable) {
        editor.putBoolean(KEY_DARK_MODE, enable);
        editor.apply();
    }

    public boolean isDarkMode() {
        return pref.getBoolean(KEY_DARK_MODE, false);
    }

    public void setLastSyncTime(long timestamp) {
        editor.putLong(KEY_LAST_SYNC_TIME, timestamp);
        editor.apply();
    }

    public long getLastSyncTime() {
        return pref.getLong(KEY_LAST_SYNC_TIME, 0);
    }
}
