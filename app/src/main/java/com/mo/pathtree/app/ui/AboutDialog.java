package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AboutDialog {

    private Activity activity;
    private FrameLayout overlay;
    private LinearLayout dialogBox;
    private String version;
    private String websiteUrl;
    private float density;

    public AboutDialog(Activity activity, String version, String websiteUrl) {
        this.activity = activity;
        this.version = version;
        this.websiteUrl = websiteUrl;
        this.density = activity.getResources().getDisplayMetrics().density;
        buildDialog();
    }

    private void buildDialog() {
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setVisibility(View.GONE);
        overlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { dismiss(); }
            });

        dialogBox = new LinearLayout(activity);
        dialogBox.setOrientation(LinearLayout.VERTICAL);
        dialogBox.setGravity(Gravity.CENTER_HORIZONTAL);
        dialogBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { /* block */ }
            });

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF0C0C0E);
        bg.setStroke((int) (1 * density), 0xFF27272A);
        bg.setCornerRadius(32 * density);
        dialogBox.setBackground(bg);

        int pad = (int) (32 * density);
        dialogBox.setPadding(pad, pad, pad, pad);

        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.gravity = Gravity.CENTER;
        dlp.leftMargin = (int) (16 * density);
        dlp.rightMargin = (int) (16 * density);
        dialogBox.setLayoutParams(dlp);

        // PT Logo
        FrameLayout logoFrame = new FrameLayout(activity);
        GradientDrawable logoBg = new GradientDrawable();
        logoBg.setColor(0xFFF4F4F5);
        logoBg.setCornerRadius(16 * density);
        logoFrame.setBackground(logoBg);
        int logoSize = (int) (64 * density);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(logoSize, logoSize);
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        logoFrame.setLayoutParams(logoLp);

        TextView ptText = new TextView(activity);
        ptText.setText("PT");
        ptText.setTextColor(0xFF09090B);
        ptText.setTextSize(24);
        ptText.setGravity(Gravity.CENTER);
        logoFrame.addView(ptText, new FrameLayout.LayoutParams(
                              ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        dialogBox.addView(logoFrame);

        // App name
        TextView appName = new TextView(activity);
        appName.setText("PathTree");
        appName.setTextColor(0xFFF4F4F5);
        appName.setTextSize(26);
        appName.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameLp.topMargin = (int) (16 * density);
        appName.setLayoutParams(nameLp);
        dialogBox.addView(appName);

        // Version pill
        TextView versionPill = new TextView(activity);
        versionPill.setText("v" + version);
        versionPill.setTextColor(0xFF71717A);
        versionPill.setTextSize(12);
        versionPill.setTypeface(android.graphics.Typeface.MONOSPACE);
        versionPill.setGravity(Gravity.CENTER);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0xFF18181B);
        pillBg.setStroke((int) (1 * density), 0xFF27272A);
        pillBg.setCornerRadius(100 * density);
        versionPill.setBackground(pillBg);
        int pillPadH = (int) (12 * density);
        int pillPadV = (int) (4 * density);
        versionPill.setPadding(pillPadH, pillPadV, pillPadH, pillPadV);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.topMargin = (int) (12 * density);
        pillLp.gravity = Gravity.CENTER_HORIZONTAL;
        versionPill.setLayoutParams(pillLp);
        dialogBox.addView(versionPill);

        // Description
        TextView desc = new TextView(activity);
        desc.setText(activity.getString(activity.getResources().getIdentifier(
                                            "about_description", "string", activity.getPackageName())));
        desc.setTextColor(0xFF71717A);
        desc.setTextSize(15);
        desc.setGravity(Gravity.CENTER);
        desc.setLineSpacing(4 * density, 1f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = (int) (20 * density);
        desc.setLayoutParams(descLp);
        dialogBox.addView(desc);

        // Developer Card via WebView — الكود من web app بالضبط
        WebView devCard = new WebView(activity);
        devCard.setBackgroundColor(0x00000000);
        devCard.getSettings().setJavaScriptEnabled(false);
        devCard.getSettings().setLoadWithOverviewMode(true);
        devCard.getSettings().setUseWideViewPort(true);
        devCard.setOverScrollMode(View.OVER_SCROLL_NEVER);
        devCard.setVerticalScrollBarEnabled(false);
        devCard.setHorizontalScrollBarEnabled(false);
        devCard.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    return true;
                }
            });

        // كود HTML من التصميم — نسخ حرفي
        String devHtml = "<!DOCTYPE html><html><head>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>"
            + "* { margin:0; padding:0; box-sizing:border-box; -webkit-tap-highlight-color:transparent; user-select:none; }"
            + "body { display:flex; justify-content:center; align-items:center; min-height:100px; background:transparent; overflow:hidden; font-family:sans-serif; }"
            + "@keyframes shimmer { 0%{transform:translateX(-100%)} 100%{transform:translateX(100%)} }"
            + ".card { position:relative; width:100%; padding:28px; border-radius:16px; background:#09090b; border:1px solid #27272a; overflow:hidden; text-align:center; }"
            + ".card:hover { border-color:#3f3f46; }"
            + ".shimmer-wrap { position:absolute; inset:0; width:100%; height:100%; overflow:hidden; }"
            + ".shimmer { position:absolute; inset:0; width:100%; height:100%; background:linear-gradient(to right,transparent,rgba(255,255,255,0.08),transparent); transform:translateX(-100%); animation:shimmer 2.5s infinite linear; }"
            + ".radial { position:absolute; top:-48px; right:-48px; width:128px; height:128px; background:rgba(63,63,70,0.1); border-radius:50%; filter:blur(30px); }"
            + ".inner { position:relative; z-index:10; }"
            + ".label { font-size:11px; text-transform:uppercase; letter-spacing:0.25em; font-weight:500; color:#71717a; margin-bottom:10px; }"
            + ".name-row { display:flex; align-items:center; justify-content:center; gap:8px; margin-bottom:6px; }"
            + ".name { font-size:24px; font-weight:500; letter-spacing:-0.02em; background:linear-gradient(to bottom right,#ffffff,#e4e4e7,#71717a); -webkit-background-clip:text; -webkit-text-fill-color:transparent; }"
            + ".role { font-size:13px; color:#a1a1aa; font-weight:500; }"
            + ".dot { display:inline-block; width:4px; height:4px; border-radius:50%; background:#3f3f46; margin:0 6px; vertical-align:middle; }"
            + "</style></head><body>"
            + "<div class='card'>"
            + "<div class='shimmer-wrap'><div class='shimmer'></div></div>"
            + "<div class='radial'></div>"
            + "<div class='inner'>"
            + "<div class='label'>Engineered By</div>"
            + "<div class='name-row'>"
            + "<span class='name'>Mouatez Mo</span>"
            + "</div>"
            + "<div class='role'>Independent Developer<span class='dot'></span>UI Designer</div>"
            + "</div></div></body></html>";

        devCard.loadDataWithBaseURL(null, devHtml, "text/html", "UTF-8", null);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (135 * density));
        cardLp.topMargin = (int) (20 * density);
        devCard.setLayoutParams(cardLp);
        dialogBox.addView(devCard);

        // Website button
        LinearLayout webBtn = new LinearLayout(activity);
        webBtn.setOrientation(LinearLayout.HORIZONTAL);
        webBtn.setGravity(Gravity.CENTER);

        GradientDrawable webBg = new GradientDrawable();
        webBg.setColor(0xFF18181B);
        webBg.setStroke((int) (1 * density), 0xFF27272A);
        webBg.setCornerRadius(12 * density);
        webBtn.setBackground(webBg);

        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * density));
        webLp.topMargin = (int) (20 * density);
        webBtn.setLayoutParams(webLp);
        webBtn.setClickable(true);
        webBtn.setFocusable(true);
        webBtn.setOnTouchListener(new ButtonPressAnimator());

        ImageView webIcon = new ImageView(activity);
        int globeRes = activity.getResources().getIdentifier("ic_globe", "drawable", activity.getPackageName());
        if (globeRes != 0) webIcon.setImageResource(globeRes);
        webIcon.setColorFilter(0xFFA1A1AA);
        int iconSize = (int) (18 * density);
        webIcon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
        webIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        webBtn.addView(webIcon);

        TextView webText = new TextView(activity);
        webText.setText("Website");
        webText.setTextColor(0xFFD4D4D8);
        webText.setTextSize(15);
        LinearLayout.LayoutParams wtLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wtLp.leftMargin = (int) (8 * density);
        webText.setLayoutParams(wtLp);
        webBtn.addView(webText);

        webBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl)));
                    } catch (Exception e) { }
                }
            });
        dialogBox.addView(webBtn);

        // Close button (top right)
        FrameLayout dialogWrapper = new FrameLayout(activity);
        dialogWrapper.setLayoutParams(dlp);
        // نقل dialogBox إلى dialogWrapper
        dialogBox.setLayoutParams(new FrameLayout.LayoutParams(
                                      ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView closeBtn = new ImageView(activity);
        int closeRes = activity.getResources().getIdentifier("ic_close", "drawable", activity.getPackageName());
        if (closeRes != 0) closeBtn.setImageResource(closeRes);
        closeBtn.setColorFilter(0xFF71717A);
        closeBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        GradientDrawable closeBtnBg = new GradientDrawable();
        closeBtnBg.setShape(GradientDrawable.OVAL);
        closeBtnBg.setColor(0xFF18181B);
        closeBtn.setBackground(closeBtnBg);

        int closeSize = (int) (32 * density);
        FrameLayout.LayoutParams closeLp = new FrameLayout.LayoutParams(closeSize, closeSize);
        closeLp.gravity = Gravity.TOP | Gravity.RIGHT;
        closeLp.topMargin = (int) (16 * density);
        closeLp.rightMargin = (int) (16 * density);
        closeBtn.setLayoutParams(closeLp);
        closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { dismiss(); }
            });

        dialogWrapper.addView(dialogBox);
        dialogWrapper.addView(closeBtn);

        overlay.addView(dialogWrapper);
    }

    public void show() {
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView()
            .findViewById(android.R.id.content);
        if (overlay.getParent() != null) ((ViewGroup) overlay.getParent()).removeView(overlay);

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

        // animate the wrapper not dialogBox
        View wrapper = overlay.getChildAt(overlay.getChildCount() - 1);
        wrapper.setScaleX(0.95f);
        wrapper.setScaleY(0.95f);
        wrapper.setAlpha(0f);
        wrapper.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(300)
            .setInterpolator(new DecelerateInterpolator()).start();
    }

    public void dismiss() {
        View wrapper = overlay.getChildAt(overlay.getChildCount() - 1);
        wrapper.animate().scaleX(0.95f).scaleY(0.95f).alpha(0f).setDuration(200).start();
        overlay.animate().alpha(0f).setDuration(200).setStartDelay(100)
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
