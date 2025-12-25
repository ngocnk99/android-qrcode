package com.fastscan.qrcode.permission;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import androidx.fragment.app.Fragment;
import android.content.Context;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.fastscan.qrcode.R;
import android.util.Log;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;
import androidx.core.app.ActivityCompat;
public class HandlerPermission {
    private static HandlerPermission instance;

    // tạo Map để lưu trữ callback đến từng màn hình (class khác)
    private Map<String, PermissionCallback> callbacks = new HashMap<>();
    // tạo queue để xin từng quyền 1
    private Queue<PermissionRequest> permissionQueue = new LinkedList<>();
    private boolean isProcessingPermission = false;
    private static final String TAG = "HandlerPermission.qrcode";


    
    private HandlerPermission() {}


    // retunr instance // chỉ có 1 đối tượng duy nhất của class được khởi tạo
    public static HandlerPermission getInstance() {
        if (instance == null) {
            instance = new HandlerPermission();
        }
        return instance;
    }
    
    // khai báo call back
    public interface PermissionCallback {
        void onPermissionGranted(int requestCode); // khi quyền thành công
        void onPermissionDenied(int requestCode); // khi quyền bị từ chối
    }
   
    // class để bọc 1 request quyền
    private static class PermissionRequest {
        Object requester;  // Activity hoặc Fragment
        int permissionType;  // CAMERA hoặc NOTIFICATION

        PermissionRequest(Object requester, int permissionType) {
            this.requester = requester;
            this.permissionType = permissionType;
        }
    }

 


    // add callback vào Map
    public void setPermissionCallback(Object owner, PermissionCallback callback) {
        callbacks.put(owner.getClass().getName(), callback);
    }

    // xóa callback khỏi Map
    public void removePermissionCallback(Object owner) {
        callbacks.remove(owner.getClass().getName());
    }
   

    // gửi thông báo quyền thành công đến tất cả callback
    private void notifyPermissionGranted(int requestCode) {
        for (PermissionCallback callback : callbacks.values()) {
            callback.onPermissionGranted(requestCode);
        }
    }
    // gửi thông báo quyền thất bại đến tất cả callback
    private void notifyPermissionDenied(int requestCode) {
        for (PermissionCallback callback : callbacks.values()) {
            callback.onPermissionDenied(requestCode);
        }
    }

    // Phương thức chung để thêm request vào queue
    private void addPermissionRequest(Object requester, int permissionType) {
        permissionQueue.offer(new PermissionRequest(requester, permissionType));
        processNextPermission();
    }

    // Các phương thức public để yêu cầu quyền
    public void handleCameraPermission(Activity activity) {
        addPermissionRequest(activity, Permission.CAMERA_PERMISSION_CODE);
    }

    public void handleCameraPermission(Fragment fragment) {
        addPermissionRequest(fragment, Permission.CAMERA_PERMISSION_CODE);
    }

    public void handleNotificationPermission(Activity activity) {
        addPermissionRequest(activity, Permission.NOTIFICATION_PERMISSION_CODE);
    }

    public void handleNotificationPermission(Fragment fragment) {
        addPermissionRequest(fragment, Permission.NOTIFICATION_PERMISSION_CODE);
    }



    // Helper method để request permission
    private void requestPermission(Object requester, String permission, int requestCode) {
        if (requester instanceof Activity) {
            ActivityCompat.requestPermissions((Activity) requester, 
                new String[]{permission}, requestCode);
        } else if (requester instanceof Fragment) {
            ((Fragment) requester).requestPermissions(
                new String[]{permission}, requestCode);
        }
    }



    // kiểm tra queue và switch case để xử lý 1 quyền
    private void processNextPermission() {
        Log.d(TAG, "Processing permission status: " + isProcessingPermission);

        if (isProcessingPermission || permissionQueue.isEmpty()) {
            return;
        }

        isProcessingPermission = true;
        PermissionRequest request = permissionQueue.peek();
        Log.d(TAG, "Processing permission: " + request.permissionType);

        switch (request.permissionType) {
            case Permission.CAMERA_PERMISSION_CODE:
                processCameraPermission(request.requester);
                break;
            case Permission.NOTIFICATION_PERMISSION_CODE:
                processNotificationPermission(request.requester);
                break;
        }
    }

    // xử lý kiểm tra quyền và yêu cầu quyền (camera)
    private void processCameraPermission(Object requester) {
        Context context = getContextFromRequester(requester);
        Activity activity = getActivityFromRequester(requester);
        
        if (context == null || activity == null) {
            permissionProcessed();
            return;
        }

        if (Permission.hasCameraPermission(context)) {
            notifyPermissionGranted(Permission.CAMERA_PERMISSION_CODE);
            permissionProcessed();
        } else {
            if (Permission.isPermissionPermanentlyDenied(activity, Manifest.permission.CAMERA)) {
                // showSettingsDialog(activity,
                //     activity.getString(R.string.camera_permission),
                //     activity.getString(R.string.camera_permission_des) + ". " +
                //         activity.getString(R.string.enable_permission_setting),
                //     Permission.CAMERA_PERMISSION_CODE);
            } else {
                requestPermission(requester, Manifest.permission.CAMERA, Permission.CAMERA_PERMISSION_CODE);
            }
        }
    }

    // xử lý kiểm tra quyền và yêu cầu quyền (notification)
    private void processNotificationPermission(Object requester) {
        Context context = getContextFromRequester(requester);
        Activity activity = getActivityFromRequester(requester);
        
        if (context == null || activity == null) {
            permissionProcessed();
            return;
        }

        if (Permission.hasNotificationPermission(context)) {
            notifyPermissionGranted(Permission.NOTIFICATION_PERMISSION_CODE);
            permissionProcessed();
        } else {
            if (Permission.isPermissionPermanentlyDenied(activity, Manifest.permission.POST_NOTIFICATIONS)) {
                // showSettingsDialog(activity,
                //     activity.getString(R.string.notification_permission),
                //     activity.getString(R.string.notification_permission_des) + ". " +
                //         activity.getString(R.string.enable_permission_setting),
                //     Permission.NOTIFICATION_PERMISSION_CODE);
            } else {
                requestPermission(requester, Manifest.permission.POST_NOTIFICATIONS, 
                    Permission.NOTIFICATION_PERMISSION_CODE);
            }
        }
    }
    
    // đánh dấu xử lý xong 1 quyền và tiếp tục queue
    private void permissionProcessed() {
        isProcessingPermission = false;
        permissionQueue.poll();
        processNextPermission();
    }

    // Helper methods để lấy Context và Activity
    private Context getContextFromRequester(Object requester) {
        if (requester instanceof Activity) {
            return (Activity) requester;
        } else if (requester instanceof Fragment) {
            return ((Fragment) requester).getContext();
        }
        return null;
    }

    private Activity getActivityFromRequester(Object requester) {
        if (requester instanceof Activity) {
            return (Activity) requester;
        } else if (requester instanceof Fragment) {
            return ((Fragment) requester).getActivity();
        }
        return null;
    }




    private void showSettingsDialog(Activity activity, String title, String message, final int requestCode) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.settings, (dialog, which) -> {
                    dialog.dismiss();
                    openAppSettings(activity);
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    dialog.dismiss();
                    notifyPermissionDenied(requestCode);
                    permissionProcessed();

                })
                .setOnCancelListener(dialog -> {
                    notifyPermissionDenied(requestCode);
                    permissionProcessed();
                })
                .setCancelable(true)
                .show();
    }

    private void openAppSettings(Activity activity) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
        intent.setData(uri);
        activity.startActivity(intent);
    }

    public void handlePermissionResult(Context context, int requestCode, int[] grantResults) {

        if (grantResults.length > 0) {
            permissionProcessed();
            if (grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                notifyPermissionGranted(requestCode);
            } else {
                Permission.markPermissionDenied(context,requestCode);
                notifyPermissionDenied(requestCode);
            }
        }
    }


}