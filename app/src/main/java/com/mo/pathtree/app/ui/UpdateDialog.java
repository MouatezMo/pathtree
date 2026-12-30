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
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class UpdateDialog {

    private Activity activity;
    private FrameLayout overlay;
    private LinearLayout dialogBox;
    private String version;
    private String downloadUrl;
    private String message;
    private float density;
    private boolean isShowing = false;
    private boolean forceUpdate;

    public UpdateDialog(Activity activity, String version, String downloadUrl,
                        String message, boolean forceUpdate) {
        this.activity = activity;
        this.version = version;
        this.downloadUrl = downloadUrl;
        this.forceUpdate = forceUpdate;
        this.density = activity.getResources().getDisplayMetrics().density;
        this.message = (message == null || message.isEmpty())
            ? activity.getString(activity.getResources().getIdentifier(
                "update_message", "string", activity.getPackageName()))
            : message;
        buildDialog();
    }

    private void buildDialog() {
        // Overlay — لا يُغلق بالنقر
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setVisibility(View.GONE);
        // لا نضع onClickListener عليه — يبقى مفتوحاً

        // Dialog
        dialogBox = new LinearLayout(activity);
        dialogBox.setOrientation(LinearLayout.VERTICAL);
        dialogBox.setGravity(Gravity.CENTER_HORIZONTAL);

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
        dlp.leftMargin = (int) (24 * density);
        dlp.rightMargin = (int) (24 * density);
        dialogBox.setLayoutParams(dlp);

        // Cloud icon via WebView — كود الويب بالضبط
        WebView cloudView = new WebView(activity);
        cloudView.setBackgroundColor(0x00000000);
        cloudView.getSettings().setJavaScriptEnabled(false);
        cloudView.getSettings().setLoadWithOverviewMode(true);
        cloudView.getSettings().setUseWideViewPort(true);
        cloudView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        cloudView.setVerticalScrollBarEnabled(false);
        cloudView.setHorizontalScrollBarEnabled(false);
        // إزالة تأثيرات اللمس
        cloudView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, android.view.MotionEvent event) {
                    return true; // تجاهل كل اللمسات
                }
            });

        // كود HTML من web app تماماً كما هو
        String cloudHtml = "<!DOCTYPE html><html><head>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>"
            + "* { margin:0; padding:0; box-sizing:border-box; -webkit-tap-highlight-color:transparent; }"
            + "body { display:flex; justify-content:center; align-items:center; height:100vh; background:transparent; overflow:hidden; }"
            + ".wrap { position:relative; }"
            + ".glow { position:absolute; inset:0; background:rgba(52,211,153,0.2); border-radius:50%; filter:blur(20px); }"
            + ".box { width:80px; height:80px; border-radius:24px; background:#18181b; display:flex; align-items:center; justify-content:center;"
            + " position:relative; z-index:10; border:1px solid rgba(52,211,153,0.2);"
            + " box-shadow:0 0 15px rgba(52,211,153,0.1); }"
            + "</style></head><body>"
            + "<div class='wrap'><div class='glow'></div>"
            + "<div class='box'>"
            + "<img src='file:///android_asset/ic_cloud_download.svg' style='width:40px;height:40px;'/>"
            + "</img></div></div></body></html>";

        cloudView.loadDataWithBaseURL(null, cloudHtml, "text/html", "UTF-8", null);

        LinearLayout.LayoutParams cloudLp = new LinearLayout.LayoutParams(
            (int) (140 * density), (int) (140 * density));
        cloudLp.gravity = Gravity.CENTER_HORIZONTAL;
        cloudView.setLayoutParams(cloudLp);
        dialogBox.addView(cloudView);

        // Title
        TextView title = new TextView(activity);
        title.setText("Update Available");
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = (int) (8 * density);
        title.setLayoutParams(titleLp);
        dialogBox.addView(title);

        // Version badge with pulsing dot
        LinearLayout versionBadge = new LinearLayout(activity);
        versionBadge.setOrientation(LinearLayout.HORIZONTAL);
        versionBadge.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(0xFF18181B);
        badgeBg.setStroke((int) (1 * density), 0xFF27272A);
        badgeBg.setCornerRadius(8 * density);
        versionBadge.setBackground(badgeBg);
        int bPad = (int) (8 * density);
        versionBadge.setPadding(bPad * 2, bPad, bPad * 2, bPad);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.topMargin = (int) (12 * density);
        badgeLp.gravity = Gravity.CENTER_HORIZONTAL;
        versionBadge.setLayoutParams(badgeLp);

        // Pulsing dot
        final View pulseDot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(0xFF34D399);
        pulseDot.setBackground(dotBg);
        pulseDot.setLayoutParams(new LinearLayout.LayoutParams(
                                     (int) (6 * density), (int) (6 * density)));
        versionBadge.addView(pulseDot);

        // animate pulse
        pulseDot.animate().alpha(0.3f).setDuration(800).setStartDelay(0)
            .withEndAction(new Runnable() {
                @Override
                public void run() {
                    pulseDot.animate().alpha(1f).setDuration(800)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                pulseDot.animate().alpha(0.3f).setDuration(800)
                                    .withEndAction(this).start();
                            }
                        }).start();
                }
            }).start();

        TextView versionText = new TextView(activity);
        versionText.setText(version);
        versionText.setTextColor(0xFFA1A1AA);
        versionText.setTextSize(12);
        versionText.setTypeface(android.graphics.Typeface.MONOSPACE);
        LinearLayout.LayoutParams vtLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vtLp.leftMargin = (int) (8 * density);
        versionText.setLayoutParams(vtLp);
        versionBadge.addView(versionText);

        dialogBox.addView(versionBadge);

        // Message
        TextView msg = new TextView(activity);
        msg.setText(message);
        msg.setTextColor(0xFF71717A);
        msg.setTextSize(15);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(4 * density, 1f);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = (int) (20 * density);
        msg.setLayoutParams(msgLp);
        dialogBox.addView(msg);

        // Download button (green)
        TextView btnDownload = new TextView(activity);
        btnDownload.setText("Direct Download");
        btnDownload.setTextColor(0xFF09090B);
        btnDownload.setTextSize(14);
        btnDownload.setGravity(Gravity.CENTER);
        GradientDrawable dlBg = new GradientDrawable();
        dlBg.setColor(0xFF34D399);
        dlBg.setCornerRadius(12 * density);
        btnDownload.setBackground(dlBg);
        LinearLayout.LayoutParams dlBtnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (52 * density));
        dlBtnLp.topMargin = (int) (24 * density);
        btnDownload.setLayoutParams(dlBtnLp);
        btnDownload.setOnTouchListener(new ButtonPressAnimator());
        btnDownload.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl));
                        activity.startActivity(intent);
                    } catch (Exception e) { }
                    dismiss();
                }
            });
        dialogBox.addView(btnDownload);

        // Remind Me Later
        TextView btnLater = new TextView(activity);
        btnLater.setText("Remind Me Later");
        btnLater.setTextColor(0xFF71717A);
        btnLater.setTextSize(14);
        btnLater.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (52 * density));
        laterLp.topMargin = (int) (8 * density);
        btnLater.setLayoutParams(laterLp);

        GradientDrawable laterBg = new GradientDrawable();
        laterBg.setColor(0x00000000);
        laterBg.setCornerRadius(12 * density);
        btnLater.setBackground(laterBg);

        btnLater.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { dismiss(); }
            });
        
        if (forceUpdate) {
            btnLater.setVisibility(View.GONE);
        }
        
        dialogBox.addView(btnLater);

        overlay.addView(dialogBox);
    }

    public boolean isShowing() { return isShowing; }

    public void show() {
        isShowing = true;
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView()
            .findViewById(android.R.id.content);

        if (overlay.getParent() != null)
            ((ViewGroup) overlay.getParent()).removeView(overlay);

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

        dialogBox.setScaleX(0.95f);
        dialogBox.setScaleY(0.95f);
        dialogBox.setAlpha(0f);
        dialogBox.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(300)
            .setInterpolator(new DecelerateInterpolator()).start();
    }

    public void dismiss() {
        isShowing = false;
        dialogBox.animate().scaleX(0.95f).scaleY(0.95f).alpha(0f).setDuration(200).start();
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
