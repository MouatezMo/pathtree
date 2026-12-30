package com.mo.pathtree.app.core;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

public class ClipboardHelper {

    /**
     * ينسخ النص إلى الحافظة
     * @return true إذا نجح النسخ
     */
    public static boolean copy(Context context, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager)
                context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                cm.setPrimaryClip(clip);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
