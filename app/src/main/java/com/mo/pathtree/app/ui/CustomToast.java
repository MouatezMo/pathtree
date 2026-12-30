package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;

public class CustomToast {

    public static void show(Activity activity, String message) {
        final float density = activity.getResources().getDisplayMetrics().density;

        final ViewGroup root = (ViewGroup) activity.getWindow().getDecorView()
            .findViewById(android.R.id.content);

        // ── Toast Container ──
        final LinearLayout toast = new LinearLayout(activity);
        toast.setOrientation(LinearLayout.HORIZONTAL);
        toast.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF27272A);
        bg.setStroke((int)(1 * density), 0x803F3F46);
        bg.setCornerRadius(100 * density);
        toast.setBackground(bg);

        int padH = (int)(16 * density);
        int padV = (int)(10 * density);
        toast.setPadding(padH, padV, padH, padV);
        toast.setElevation(8 * density);

        // ── Checkmark Text ──
        ImageView icon = new ImageView(activity);
        icon.setImageResource(activity.getResources().getIdentifier("ic_check", "drawable", activity.getPackageName()));
        icon.setColorFilter(0xFF71717A);
        int iconSize = (int)(16 * density);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        icon.setLayoutParams(iconLp);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        toast.addView(icon);

        // ── Message ──
        TextView tv = new TextView(activity);
        tv.setText(message);
        tv.setTextColor(0xFFE4E4E7);
        tv.setTextSize(12);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tvLp.leftMargin = (int)(8 * density);
        tv.setLayoutParams(tvLp);
        toast.addView(tv);

        // ── Position ──
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = (int)(96 * density);
        toast.setLayoutParams(lp);

        // ── Animate In ──
        toast.setAlpha(0f);
        toast.setTranslationY(16 * density);
        root.addView(toast);

        toast.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(250)
            .setInterpolator(new DecelerateInterpolator())
            .start();

        // ── Animate Out after 2 seconds ──
        toast.postDelayed(new Runnable() {
                @Override
                public void run() {
                    toast.animate()
                        .alpha(0f)
                        .translationY(16 * density)
                        .setDuration(250)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                root.removeView(toast);
                            }
                        }).start();
                }
            }, 2000);
    }
}
