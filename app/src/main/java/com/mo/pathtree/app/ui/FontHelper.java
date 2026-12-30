package com.mo.pathtree.app.ui;

import android.content.Context;
import android.graphics.Typeface;

public class FontHelper {

    private static Typeface jetbrainsRegular;

    public static void init(Context context) {
        try {
            jetbrainsRegular = Typeface.createFromAsset(context.getAssets(), "fonts/jetbrains_mono_regular.ttf");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Typeface getJetBrainsMono() {
        return jetbrainsRegular;
    }
}
