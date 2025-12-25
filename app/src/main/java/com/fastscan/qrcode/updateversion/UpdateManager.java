package com.fastscan.qrcode.updateversion;

import android.app.Activity;
import android.content.IntentSender.SendIntentException;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.android.gms.tasks.Task;  // Thay đổi import Task
import android.util.Log;

public class UpdateManager {
    private static final int REQUEST_CODE = 500;
    private static final String TAG = "UpdateManager";
    private final Activity activity;
    private final AppUpdateManager appUpdateManager;
    private UpdateCallback callback;

    public interface UpdateCallback {
        void onUpdateChecked(boolean hasUpdate);
        void onError(Exception e);
    }

    public UpdateManager(Activity activity) {
        this.activity = activity;
        this.appUpdateManager = AppUpdateManagerFactory.create(activity);
    }

    public void checkForUpdate(UpdateCallback callback) {
        this.callback = callback;
        Log.d(TAG, "checkForUpdate");
        
        // Kiểm tra và khởi động luồng cập nhật
        appUpdateManager.getAppUpdateInfo()
            .addOnSuccessListener(appUpdateInfo -> {
                Log.d(TAG, "getAppUpdateInfo success");
                int availability = appUpdateInfo.updateAvailability();
                logUpdateStatus(availability);

                if (availability == UpdateAvailability.UPDATE_AVAILABLE
                        && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                    startUpdateFlow(appUpdateInfo);
                    if (callback != null) {
                        callback.onUpdateChecked(true);
                    }
                } else {
                    if (callback != null) {
                        callback.onUpdateChecked(false);
                    }
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "getAppUpdateInfo failed", e);
                e.printStackTrace();
                showUpdateError();
                if (callback != null) {
                    callback.onError(e);
                }
            });
    }

    private void logUpdateStatus(int availability) {
        String status;
        switch (availability) {
            case UpdateAvailability.UNKNOWN:
                status = "UNKNOWN";
                break;
            case UpdateAvailability.UPDATE_NOT_AVAILABLE:
                status = "UPDATE_NOT_AVAILABLE";
                break;
            case UpdateAvailability.UPDATE_AVAILABLE:
                status = "UPDATE_AVAILABLE";
                break;
            case UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS:
                status = "DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS";
                break;
            default:
                status = "UNDEFINED: " + availability;
        }
        Log.d(TAG, "Update status: " + status);
    }

    private void startUpdateFlow(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    activity,
                    REQUEST_CODE
            );
        } catch (SendIntentException e) {
            e.printStackTrace();
            showUpdateError();
            if (callback != null) {
                callback.onError(e);
            }
        }
    }

    private void showUpdateError() {
        // Snackbar.make(
        //     activity.findViewById(android.R.id.content),
        //     "Không thể cập nhật. Vui lòng thử lại sau",
        //     Snackbar.LENGTH_LONG
        // ).show();
    }

    public boolean onActivityResult(int requestCode, int resultCode) {
        if (requestCode == REQUEST_CODE) {
            switch (resultCode) {
                case Activity.RESULT_OK:
                    return true;
                case Activity.RESULT_CANCELED:
                    activity.finish();
                    return false;
                default:
                    showUpdateError();
                    return false;
            }
        }
        return false;
    }
}