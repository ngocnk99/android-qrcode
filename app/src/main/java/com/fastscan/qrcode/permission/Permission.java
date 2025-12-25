package com.fastscan.qrcode.permission;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.fragment.app.Fragment;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.util.Log;

public class Permission {
    public static final int CAMERA_PERMISSION_CODE = 100;
    public static final int NOTIFICATION_PERMISSION_CODE = 101;
    private static final String PREFS_NAME = "PermissionPrefs";
    private static final String DENIED_PREFIX = "denied_";
    private static final String TAG = "HandlerPermission.qrcode";

    // Camera permission checks
    public static boolean hasCameraPermission(Activity activity) {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasCameraPermission(Fragment fragment) {
        Context context = fragment.getContext();
        return context != null && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasCameraPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED;
    }

    // Notification permission checks
    public static boolean hasNotificationPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) 
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static boolean hasNotificationPermission(Fragment fragment) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Context context = fragment.getContext();
            return context != null && 
                   ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) 
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static boolean hasNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) 
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    // Request permissions
    public static void requestCameraPermission(Activity activity) {
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_CODE);
    }

    public static void requestCameraPermission(Fragment fragment) {
        fragment.requestPermissions(
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_CODE);
    }

    public static void requestNotificationPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_CODE);
        }
    }

    public static void requestNotificationPermission(Fragment fragment) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            fragment.requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                NOTIFICATION_PERMISSION_CODE);
        }
    }

    // Permission denial tracking
    private static boolean hasUserDeniedPermission(Context context, String permission) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(DENIED_PREFIX + permission, false);
    }

    public static String getPermissionByCode(int PERMISSION_CODE) {
        switch (PERMISSION_CODE) {
            case 100:
                return Manifest.permission.CAMERA;
            case 101:
               return Manifest.permission.POST_NOTIFICATIONS;
        }
        return "";
    }
    public static void markPermissionDenied(Context context, int PERMISSION_CODE) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(DENIED_PREFIX + getPermissionByCode(PERMISSION_CODE), true).apply();
    }

    public static boolean isPermissionPermanentlyDenied(Activity activity, String permission) {
        // Kiểm tra xem quyền đã bị từ chối chưa
        boolean isPermissionDenied = ContextCompat.checkSelfPermission(activity, permission) 
                == PackageManager.PERMISSION_DENIED;
                
        // Kiểm tra xem người dùng đã từng từ chối quyền này chưa
        boolean shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
        boolean userDeniedPermission = hasUserDeniedPermission(activity, permission);
        Log.d(TAG, "isPermissionDenied: " + isPermissionDenied);
        Log.d(TAG, "shouldShowRationale: " + shouldShowRationale);
        Log.d(TAG, "userDeniedPermission: " + userDeniedPermission);

        // Quyền bị từ chối vĩnh viễn khi:
        // 1. Quyền đang bị từ chối (PERMISSION_DENIED)
        // 2. Không thể hiện rationale dialog (shouldShowRationale = false)
        // 3. Người dùng đã từng từ chối ít nhất một lần (dùng SharedPreferences để track)
        return isPermissionDenied && !shouldShowRationale && userDeniedPermission;
    }
}