package com.fastscan.qrcode.firebase;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.fastscan.qrcode.R;

public class RemoteConfigManager {
    private static final String TAG = "RemoteConfigManager";
    private static RemoteConfigManager instance;
    private FirebaseRemoteConfig mFirebaseRemoteConfig;
    

    private RemoteConfigManager() {
        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600) // 1 giờ
                .build();
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings);

        // Set giá trị mặc định
        mFirebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults);
    }

    public static RemoteConfigManager getInstance() {
        if (instance == null) {
            instance = new RemoteConfigManager();
        }
        return instance;
    }

    public void fetchAndActivate(@NonNull OnRemoteConfigFetchListener listener) {
        mFirebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Remote config fetched and activated");
                        listener.onSuccess();
                    } else {
                        Log.e(TAG, "Remote config fetch failed", task.getException());
                        listener.onError(task.getException());
                    }
                });
    }

    // Các phương thức getter cho từng loại giá trị
    public String getString(String key) {
        return mFirebaseRemoteConfig.getString(key);
    }

    public boolean getBoolean(String key) {
        return mFirebaseRemoteConfig.getBoolean(key);
    }

    public long getLong(String key) {
        return mFirebaseRemoteConfig.getLong(key);
    }

    public double getDouble(String key) {
        return mFirebaseRemoteConfig.getDouble(key);
    }


    // Interface callback
    public interface OnRemoteConfigFetchListener {
        void onSuccess();
        void onError(Exception e);
    }
}