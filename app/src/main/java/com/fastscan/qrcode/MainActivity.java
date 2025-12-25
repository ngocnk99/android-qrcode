package com.fastscan.qrcode;

import android.os.Bundle;


import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import android.util.Log;
import android.view.View;
import android.content.Context;

import android.content.res.Resources;


import androidx.annotation.NonNull;
import android.content.pm.PackageManager;
import android.content.Intent;
import com.google.firebase.messaging.FirebaseMessaging;


import com.fastscan.qrcode.databinding.ActivityMainBinding;
import com.fastscan.qrcode.storage.GlobalVariables;
import com.fastscan.qrcode.language.LocaleHelper;
import com.fastscan.qrcode.storage.listenhook.LanguageChangeListener;
import com.fastscan.qrcode.firebase.RemoteConfigManager;
import com.fastscan.qrcode.permission.HandlerPermission;
import com.fastscan.qrcode.permission.Permission;
import com.fastscan.qrcode.R;
import android.view.WindowManager;
import android.view.Window;
import android.graphics.Color;

public class MainActivity extends AppCompatActivity implements LanguageChangeListener,  HandlerPermission.PermissionCallback  {
    private ActivityMainBinding binding;
    private NavController navController;
    private static final String TAG = "MainActivity.qrcode";
    private HandlerPermission permissionHandler;

    @Override
    protected void attachBaseContext(Context base) {
        GlobalVariables.initialize(base);
        GlobalVariables.addLanguageChangeListener(this);

        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // Khởi tạo handler và set callback
        permissionHandler = HandlerPermission.getInstance();
        permissionHandler.setPermissionCallback(this,this);

        // Xin quyền notification
        permissionHandler.handleNotificationPermission(this);

        Window window = getWindow();
        window.setFlags(
            WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS,
            WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
        );
        // Cho phép content hiện thị phía dưới status bar nhưng không ảnh hưởng navigation bar

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


 


        navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        
        // Chỉ set các màn hình chính vào AppBarConfiguration
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications, R.id.navigation_setting)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);

        // Ẩn/hiện bottom navigation và tùy chỉnh title

         // Set full screen và transparent status bar


        
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
           if (getSupportActionBar() != null) {
                    getSupportActionBar().hide();
            }
        });

        
        // Xử lý notification click
        handleNotificationClick(getIntent());

        RemoteConfigManager configManager = RemoteConfigManager.getInstance();
       
        // có thể gọi lấy dữ liệu ở các class khác
        boolean ads = configManager.getBoolean("ads");
        boolean logging = configManager.getBoolean("logging");
        Log.d(TAG, "ads: " + ads);
        Log.d(TAG, "logging: " + logging);



    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Xử lý notification click khi app đang chạy
        handleNotificationClick(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }


    @Override
    public void onLanguageChanged(String languageCode) {

        Log.d("onLanguageChanged main",languageCode);

     
        Context context = LocaleHelper.setLocale(this, languageCode);
        Resources resources = context.getResources();
        // Recreate activity để áp dụng ngôn ngữ mới
        int currentDestination = navController.getCurrentDestination().getId();
        // Log.d("recreate main","true");
        String title_menu_dashboard =  getString(R.string.title_menu_dashboard);
        // Log.d("title_menu_dashboard",title_menu_dashboard);
        recreate();


          String title_menu_dashboard1 =  getString(R.string.title_menu_dashboard);
        // Log.d("title_menu_dashboard1",title_menu_dashboard1);
        // di chuyển lại màn hình cũ
        navController.navigate(currentDestination);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        GlobalVariables.removeLanguageChangeListener(this);
        permissionHandler.removePermissionCallback(this);
    }


    // Override onRequestPermissionsResult để xử lý kết quả xin quyền
    @Override
    public void onPermissionGranted(int requestCode) {
        Log.d(TAG,"onPermissionGranted" + requestCode);

        if (requestCode == Permission.NOTIFICATION_PERMISSION_CODE) {
            // Xử lý khi được cấp quyền notification
            getFCMToken();
        }
    }

    @Override
    public void onPermissionDenied(int requestCode) {
        Log.d(TAG,"onPermissionDenied" + requestCode);

        if (requestCode == Permission.NOTIFICATION_PERMISSION_CODE) {
            // Xử lý khi bị từ chối quyền notification
//            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,  @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG,"onRequestPermissionsResult" + requestCode);

        permissionHandler.handlePermissionResult(this,requestCode, grantResults);
    }


    private void getFCMToken() {
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                    return;
                }

                // Lấy token thành công
                String token = task.getResult();
                Log.d(TAG, "FCM Token: " + token);
                
                // TODO: Gửi token này lên server của bạn
            });
    }

    private void handleNotificationClick(Intent intent) {
        if (intent.getExtras() != null) {
            // Lấy dữ liệu từ notification (nếu có)
            String customData = intent.getExtras().getString("custom_key");
            if (customData != null) {
                // TODO: Xử lý dữ liệu từ notification
                Log.d(TAG, "Notification data: " + customData);
            }
        }
    }
}