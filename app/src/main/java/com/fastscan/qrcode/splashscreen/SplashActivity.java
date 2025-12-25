package com.fastscan.qrcode.splashscreen;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;

import com.fastscan.qrcode.MainActivity;
import com.fastscan.qrcode.R;
import com.fastscan.qrcode.storage.GlobalVariables;
import com.fastscan.qrcode.language.LocaleHelper;
import com.fastscan.qrcode.updateversion.UpdateManager;
import com.fastscan.qrcode.firebase.RemoteConfigManager;
import android.content.Intent;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "SplashActivity.qrcode";
    private UpdateManager updateManager;

  
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        initializeApp();
    }

    private void initializeApp() {
        // Khởi tạo UpdateManager
        updateManager = new UpdateManager(this);
        
        // Khởi tạo RemoteConfig và fetch data
        RemoteConfigManager.getInstance().fetchAndActivate(new RemoteConfigManager.OnRemoteConfigFetchListener() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Remote config fetched successfully");
                checkForUpdates();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error fetching remote config", e);
                checkForUpdates();
            }
        });
    }

    private void checkForUpdates() {
        updateManager.checkForUpdate(new UpdateManager.UpdateCallback() {
            @Override
            public void onUpdateChecked(boolean hasUpdate) {
                if (!hasUpdate) {
                    startMainActivity();
                }
                // Nếu có update, UpdateManager sẽ tự xử lý hiển thị dialog
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error checking update", e);
                startMainActivity();
            }
        });
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (updateManager.onActivityResult(requestCode, resultCode)) {
            startMainActivity();
        }
    }
}
