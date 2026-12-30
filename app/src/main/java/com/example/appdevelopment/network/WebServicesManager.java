package com.example.appdevelopment.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebServicesManager {

    private static final String TAG = "WebServicesManager";

    // REST API Base Endpoints (Postman compatible)
    public static final String USERS_API_URL = "https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/users";
    public static final String COMPLAINTS_API_URL = "https://crudcrud.com/api/88fdb77fb0c0423c8a91be247bf2bda9/complaints";

    public interface WebServiceCallback<T> {
        void onSuccess(T responseData);
        void onError(int statusCode, String errorMessage);
    }

    private static WebServicesManager instance;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public static synchronized WebServicesManager getInstance() {
        if (instance == null) {
            instance = new WebServicesManager();
        }
        return instance;
    }

    private WebServicesManager() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    // HTTP GET WEB SERVICE
    public void executeHttpGet(String endpointUrl, WebServiceCallback<String> callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(endpointUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int statusCode = conn.getResponseCode();
                if (statusCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    String response = sb.toString();

                    mainHandler.post(() -> {
                        if (callback != null) callback.onSuccess(response);
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onError(statusCode, "HTTP GET Error: " + statusCode);
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "executeHttpGet exception", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(500, e.getMessage());
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // HTTP POST WEB SERVICE
    public void executeHttpPost(String endpointUrl, String jsonPayload, WebServiceCallback<String> callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(endpointUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Accept", "application/json");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoOutput(true);

                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                OutputStream os = conn.getOutputStream();
                os.write(input, 0, input.length);
                os.flush();
                os.close();

                int statusCode = conn.getResponseCode();
                if (statusCode == HttpURLConnection.HTTP_OK || statusCode == HttpURLConnection.HTTP_CREATED) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    String response = sb.toString();

                    mainHandler.post(() -> {
                        if (callback != null) callback.onSuccess(response);
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onError(statusCode, "HTTP POST Error: " + statusCode);
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "executeHttpPost exception", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(500, e.getMessage());
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }
}
