package com.mo.pathtree.app.util;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

public class PermissionUtil {

    public static final int REQUEST_CODE_STORAGE = 1001;
    public static final int REQUEST_CODE_MANAGE_STORAGE = 1002;

    /**
     * هل لدينا صلاحية كاملة للقراءة؟
     */
    public static boolean hasStoragePermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            // Android 11+
            return Environment.isExternalStorageManager();
        } else if (Build.VERSION.SDK_INT >= 23) {
            // Android 6-10
            return activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
        } else {
            // Android 5
            return true;
        }
    }

    /**
     * اطلب الصلاحية المناسبة حسب إصدار النظام
     */
    public static void requestStoragePermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            // Android 11+: فتح إعدادات "All Files Access"
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + activity.getPackageName()));
                activity.startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE);
            } catch (Exception e) {
                // بعض الأجهزة لا تدعم الـ intent المباشر
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                activity.startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE);
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            // Android 6-10
            activity.requestPermissions(
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                REQUEST_CODE_STORAGE
            );
        }
    }
}
