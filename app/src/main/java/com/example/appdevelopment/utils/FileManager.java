package com.example.appdevelopment.utils;

import android.content.Context;
import android.util.Log;

import com.example.appdevelopment.model.Complaint;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String TAG = "FileManager";
    private static final String EXPORT_FILE_NAME = "complaints_export.json";

    public static boolean exportComplaintsToJson(Context context, List<Complaint> list) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Complaint c : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", c.getId());
                obj.put("title", c.getTitle());
                obj.put("category", c.getCategory());
                obj.put("description", c.getDescription());
                obj.put("status", c.getStatus());
                obj.put("priority", c.getPriority());
                obj.put("date", c.getDate());
                obj.put("userEmail", c.getUserEmail());
                jsonArray.put(obj);
            }

            File file = new File(context.getFilesDir(), EXPORT_FILE_NAME);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(jsonArray.toString(4).getBytes(StandardCharsets.UTF_8));
            fos.close();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error exporting complaints to JSON file", e);
            return false;
        }
    }

    public static List<Complaint> importComplaintsFromJson(Context context) {
        List<Complaint> list = new ArrayList<>();
        File file = new File(context.getFilesDir(), EXPORT_FILE_NAME);
        if (!file.exists()) {
            return list;
        }

        try {
            FileInputStream fis = new FileInputStream(file);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            fis.close();

            JSONArray jsonArray = new JSONArray(sb.toString());
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Complaint c = new Complaint(
                        obj.optInt("id", 0),
                        obj.optString("title", ""),
                        obj.optString("category", ""),
                        obj.optString("description", ""),
                        obj.optString("status", "Pending"),
                        obj.optString("priority", "Medium"),
                        obj.optString("date", ""),
                        obj.optString("userEmail", "student@uiit.edu.pk")
                );
                list.add(c);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error importing complaints from JSON file", e);
        }

        return list;
    }

    public static String getExportFilePath(Context context) {
        File file = new File(context.getFilesDir(), EXPORT_FILE_NAME);
        return file.getAbsolutePath();
    }
}
