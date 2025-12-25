// StorageManager.java
package com.fastscan.qrcode.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.util.Map;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class StorageManager {
    private static StorageManager instance;
    private static final String PREF_NAME = "AppStorage";
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private final Gson gson;
    
    private StorageManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
        gson = new Gson();
    }
    
    public static synchronized StorageManager getInstance(Context context) {
        if (instance == null) {
            instance = new StorageManager(context.getApplicationContext());
        }
        return instance;
    }
    
    // Lưu String
    public void setString(String key, String value) {
        editor.putString(key, value).apply();
    }
    
    // Lưu int
    public void setInt(String key, int value) {
        editor.putInt(key, value).apply();
    }
    
    // Lưu long
    public void setLong(String key, long value) {
        editor.putLong(key, value).apply();
    }
    
    // Lưu float
    public void setFloat(String key, float value) {
        editor.putFloat(key, value).apply();
    }
    
    // Lưu boolean
    public void setBoolean(String key, boolean value) {
        editor.putBoolean(key, value).apply();
    }
    
    // Lưu object (serialize thành JSON)
    public void setObject(String key, Object value) {
        String jsonString = gson.toJson(value);
        editor.putString(key, jsonString).apply();
    }
    
    // Lấy String
    public String getString(String key, String defaultValue) {
        return preferences.getString(key, defaultValue);
    }
    
    // Lấy int
    public int getInt(String key, int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }
    
    // Lấy long
    public long getLong(String key, long defaultValue) {
        return preferences.getLong(key, defaultValue);
    }
    
    // Lấy float
    public float getFloat(String key, float defaultValue) {
        return preferences.getFloat(key, defaultValue);
    }
    
    // Lấy boolean
    public boolean getBoolean(String key, boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }
    
    // Lấy object (deserialize từ JSON)
    public <T> T getObject(String key, Type typeOfT) {
        String jsonString = preferences.getString(key, null);
        if (jsonString == null) {
            return null;
        }
        return gson.fromJson(jsonString, typeOfT);
    }
    
    // Xóa một key
    public void remove(String key) {
        editor.remove(key).apply();
    }
    
    // Xóa tất cả dữ liệu
    public void clear() {
        editor.clear().apply();
    }
    
    // Kiểm tra key có tồn tại
    public boolean contains(String key) {
        return preferences.contains(key);
    }
    
    // Lấy tất cả keys
    public Map<String, ?> getAllKeys() {
        return preferences.getAll();
    }
}