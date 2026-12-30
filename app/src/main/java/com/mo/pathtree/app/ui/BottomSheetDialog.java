package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class BottomSheetDialog {

    public interface OnMenuItemClickListener {
        void onCheckUpdate();
        void onAbout();
        void onFeedback();
    }

    private Activity activity;
    private FrameLayout overlay;
    private LinearLayout sheet;
    private OnMenuItemClickListener listener;
    private boolean hasUpdate;
    private float density;

    public BottomSheetDialog(Activity activity, boolean hasUpdate,
                             OnMenuItemClickListener listener) {
        this.activity = activity;
        this.hasUpdate = hasUpdate;
        this.listener = listener;
        this.density = activity.getResources().getDisplayMetrics().density;
        buildSheet();
    }

    private void buildSheet() {
        // Overlay
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setVisibility(View.GONE);
        overlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { dismiss(); }
            });

        // Sheet
        sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { /* block */ }
            });

        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(0xFF0C0C0E);
        sheetBg.setStroke((int) (1 * density), 0xFF27272A);
        float r = 32 * density;
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);

        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheet.setLayoutParams(sheetLp);

        int padH = (int) (24 * density);
        sheet.setPadding(padH, 0, padH, 0);

        // Handle bar
        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(0xFF27272A);
        handleBg.setCornerRadius(100 * density);
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
            (int) (48 * density), (int) (6 * density));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.topMargin = (int) (12 * density);
        hLp.bottomMargin = (int) (24 * density);
        handle.setLayoutParams(hLp);
        sheet.addView(handle);

        // 1. Check for Updates
        sheet.addView(createMenuItem(
                          getResId("ic_update"),
                          "Check for Updates",
                          "Ensure you have the latest features",
                          true, // green hover
                          new View.OnClickListener() {
                              @Override
                              public void onClick(View v) {
                                  animatePress(v);
                                  dismiss();
                                  v.postDelayed(new Runnable() {
                                          @Override
                                          public void run() {
                                              if (listener != null) listener.onCheckUpdate();
                                          }
                                      }, 300);
                              }
                          }));

        // 2. About PathTree
        sheet.addView(createMenuItem(
                          getResId("ic_about"),
                          "About PathTree",
                          "Version info, developer, and links",
                          false,
                          new View.OnClickListener() {
                              @Override
                              public void onClick(View v) {
                                  animatePress(v);
                                  dismiss();
                                  v.postDelayed(new Runnable() {
                                          @Override
                                          public void run() {
                                              if (listener != null) listener.onAbout();
                                          }
                                      }, 300);
                              }
                          }));

        // 3. Send Feedback
        sheet.addView(createMenuItem(
                          getResId("ic_feedback"),
                          "Send Feedback",
                          "Report bugs or suggest features",
                          false,
                          new View.OnClickListener() {
                              @Override
                              public void onClick(View v) {
                                  animatePress(v);
                                  dismiss();
                                  v.postDelayed(new Runnable() {
                                          @Override
                                          public void run() {
                                              if (listener != null) listener.onFeedback();
                                          }
                                      }, 300);
                              }
                          }));

        // Bottom spacer
        View spacer = new View(activity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                                   ViewGroup.LayoutParams.MATCH_PARENT, (int) (24 * density)));
        sheet.addView(spacer);

        overlay.addView(sheet);
    }

    private LinearLayout createMenuItem(int iconRes, String title, String subtitle,
                                        final boolean isGreenHover, View.OnClickListener click) {
        final float d = density;

        final LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = (int)(16 * d);
        row.setPadding(pad, pad, pad, pad);
        row.setClickable(true);
        row.setFocusable(true);

        // Default: no background/border
        final GradientDrawable rowBg = new GradientDrawable();
        rowBg.setColor(0x00000000);
        rowBg.setCornerRadius(16 * d);
        rowBg.setStroke((int)(1 * d), 0x00000000);
        row.setBackground(rowBg);

        // NO ripple — custom press effect instead

        // Icon circle
        final FrameLayout iconFrame = new FrameLayout(activity);
        final GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(0xFF18181B);
        circleBg.setStroke((int)(1 * d), 0xFF27272A);
        iconFrame.setBackground(circleBg);
        int circleSize = (int)(48 * d);
        iconFrame.setLayoutParams(new LinearLayout.LayoutParams(circleSize, circleSize));

        final ImageView icon = new ImageView(activity);
        if (iconRes != 0) icon.setImageResource(iconRes);
        icon.setColorFilter(0xFFA1A1AA);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int iconSize = (int)(24 * d);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(iconSize, iconSize);
        iconLp.gravity = Gravity.CENTER;
        icon.setLayoutParams(iconLp);
        iconFrame.addView(icon);

        // Ping dot
        if (hasUpdate && isGreenHover) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(0xFF34D399);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(
                (int)(8 * d), (int)(8 * d));
            dotLp.gravity = Gravity.TOP | Gravity.RIGHT;
            dotLp.topMargin = (int)(2 * d);
            dotLp.rightMargin = (int)(2 * d);
            dot.setLayoutParams(dotLp);
            iconFrame.addView(dot);
        }

        row.addView(iconFrame);

        // Text
        LinearLayout textArea = new LinearLayout(activity);
        textArea.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.leftMargin = (int)(16 * d);
        textArea.setLayoutParams(textLp);

        final TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFE4E4E7);
        tvTitle.setTextSize(18);
        textArea.addView(tvTitle);

        final TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextColor(0xFF71717A);
        tvSub.setTextSize(15);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = (int)(2 * d);
        tvSub.setLayoutParams(subLp);
        textArea.addView(tvSub);

        row.addView(textArea);

        // Touch listener — press effect
        final View.OnClickListener finalClick = click;
        row.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    switch (event.getAction()) {
                        case android.view.MotionEvent.ACTION_DOWN:
                            // Scale down
                            row.animate().scaleX(0.98f).scaleY(0.98f).setDuration(80).start();
                            // Show bg + border
                            rowBg.setColor(0xFF151519);
                            rowBg.setStroke((int)(1 * d), 0xFF1E1E21);
                            row.setBackground(rowBg);
                            // Icon circle color change
                            if (isGreenHover) {
                                circleBg.setColor(0xFF152623);
                                circleBg.setStroke((int)(1 * d), 0xFF144336);
                                icon.setColorFilter(0xFF34D399);
                                tvTitle.setTextColor(0xFF34D399);
                            } else {
                                circleBg.setColor(0xFF27272A);
                                circleBg.setStroke((int)(1 * d), 0xFF27272A);
                            }
                            iconFrame.setBackground(circleBg);
                            break;

                        case android.view.MotionEvent.ACTION_UP:
                            resetRowState(row, rowBg, circleBg, iconFrame, icon, tvTitle, isGreenHover, d);
                            row.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                            // تنفيذ فقط إذا الإصبع مازال فوق العنصر
                            float x = event.getX();
                            float y = event.getY();
                            if (x >= 0 && x <= row.getWidth() && y >= 0 && y <= row.getHeight()) {
                                if (finalClick != null) finalClick.onClick(v);
                            }
                            break;

                        case android.view.MotionEvent.ACTION_CANCEL:
                            resetRowState(row, rowBg, circleBg, iconFrame, icon, tvTitle, isGreenHover, d);
                            row.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                            break;
                    }
                    return true;
                }
            });

        return row;
    }

    private void resetRowState(LinearLayout row, GradientDrawable rowBg,
                               GradientDrawable circleBg, FrameLayout iconFrame,
                               ImageView icon, TextView tvTitle,
                               boolean isGreenHover, float d) {
        rowBg.setColor(0x00000000);
        rowBg.setStroke((int)(1 * d), 0x00000000);
        row.setBackground(rowBg);

        circleBg.setColor(0xFF18181B);
        circleBg.setStroke((int)(1 * d), 0xFF27272A);
        iconFrame.setBackground(circleBg);

        icon.setColorFilter(0xFFA1A1AA);
        tvTitle.setTextColor(0xFFE4E4E7);
    }

    private void animatePress(final View v) {
        v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(80)
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
            }).start();
    }

    private int getResId(String name) {
        return activity.getResources().getIdentifier(name, "drawable", activity.getPackageName());
    }

    public void show() {
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView()
            .findViewById(android.R.id.content);

        if (overlay.getParent() != null)
            ((ViewGroup) overlay.getParent()).removeView(overlay);

        // Blur
        Bitmap blur = BlurHelper.captureBlurAndDarken(activity, 25f, 180);
        if (blur != null) {
            ImageView bg = new ImageView(activity);
            bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            bg.setImageBitmap(blur);
            overlay.addView(bg, 0, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        root.addView(overlay, new FrameLayout.LayoutParams(
                         ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(150).start();

        // Slide up
        sheet.setTranslationY(500 * density);
        sheet.animate()
            .translationY(0)
            .setDuration(350)
            .setInterpolator(new DecelerateInterpolator(2f))
            .start();
    }

    public void dismiss() {
        sheet.animate()
            .translationY(500 * density)
            .setDuration(250)
            .setInterpolator(new DecelerateInterpolator())
            .start();

        overlay.animate().alpha(0f).setDuration(250).setStartDelay(100)
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    overlay.setVisibility(View.GONE);
                    if (overlay.getParent() != null)
                        ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }).start();
    }
}
