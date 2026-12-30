package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FolderBrowserDialog {

    public interface OnFolderSelectedListener {
        void onFolderSelected(String path);
    }

    private Activity activity;
    private boolean showHidden;
    private FrameLayout overlay;
    private LinearLayout dialogBox;
    private LinearLayout listContainer;
    private TextView tvCurrentPath;
    private File currentDir;
    private OnFolderSelectedListener listener;

    public FolderBrowserDialog(Activity activity, OnFolderSelectedListener listener) {
        this.activity = activity;
        this.listener = listener;
        buildDialog();
    }

    private void buildDialog() {
        final float density = activity.getResources().getDisplayMetrics().density;

        // ── Overlay with Blur ──
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setVisibility(View.GONE);

        // ── Dialog Box ──
        dialogBox = new LinearLayout(activity);
        dialogBox.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(0xFF0C0C0E);
        dialogBg.setStroke((int) (1 * density), 0xFF27272A);
        dialogBg.setCornerRadius(32 * density);
        dialogBox.setBackground(dialogBg);

        FrameLayout.LayoutParams dialogLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (450 * density));
        dialogLp.gravity = Gravity.CENTER;
        dialogLp.leftMargin = (int) (24 * density);
        dialogLp.rightMargin = (int) (24 * density);
        dialogBox.setLayoutParams(dialogLp);

        // ── Header ──
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        int headerPadH = (int) (16 * density);
        int headerPadV = (int) (14 * density);
        header.setPadding(headerPadH, headerPadV, headerPadH, headerPadV);

        // Back/Up button
        ImageView btnUp = new ImageView(activity);
        btnUp.setImageResource(activity.getResources().getIdentifier("ic_arrow_back", "drawable", activity.getPackageName()));
        btnUp.setColorFilter(0xFFA1A1AA);
        int iconSize = (int) (24 * density);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        btnUp.setLayoutParams(iconLp);
        btnUp.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        // ripple
        int[] attrs = new int[]{android.R.attr.selectableItemBackgroundBorderless};
        android.content.res.TypedArray ta = activity.obtainStyledAttributes(attrs);
        btnUp.setBackground(ta.getDrawable(0));
        ta.recycle();
        btnUp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateUp();
                }
            });
        header.addView(btnUp);

        // Title
        TextView title = new TextView(activity);
        title.setText("Select Folder");
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(18);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = (int) (12 * density);
        title.setLayoutParams(titleLp);
        header.addView(title);

        // Close button
        ImageView btnClose = new ImageView(activity);
        btnClose.setImageResource(activity.getResources().getIdentifier("ic_close", "drawable", activity.getPackageName()));
        btnClose.setColorFilter(0xFF71717A);
        btnClose.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
        btnClose.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        android.content.res.TypedArray ta2 = activity.obtainStyledAttributes(attrs);
        btnClose.setBackground(ta2.getDrawable(0));
        ta2.recycle();
        btnClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
        header.addView(btnClose);

        dialogBox.addView(header);

        // ── Current Path ──
        tvCurrentPath = new TextView(activity);
        tvCurrentPath.setTextColor(0xFF52525B);
        tvCurrentPath.setTextSize(13);
        tvCurrentPath.setSingleLine(true);
        int pathPadH = (int) (16 * density);
        tvCurrentPath.setPadding(pathPadH, 0, pathPadH, (int) (8 * density));
        dialogBox.addView(tvCurrentPath);

        // ── Divider ──
        View divider = new View(activity);
        divider.setBackgroundColor(0xFF27272A);
        dialogBox.addView(divider, new LinearLayout.LayoutParams(
                              ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));

        // ── Scrollable List ──
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setScrollbarFadingEnabled(true);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollView.setLayoutParams(scrollLp);

        listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(listContainer, new ViewGroup.LayoutParams(
                               ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialogBox.addView(scrollView);

        // ── Bottom Divider ──
        View divider2 = new View(activity);
        divider2.setBackgroundColor(0xFF27272A);
        dialogBox.addView(divider2, new LinearLayout.LayoutParams(
                              ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));

        // ── Select Button ──
        TextView btnSelect = new TextView(activity);
        btnSelect.setText("Select This Folder");
        btnSelect.setTextColor(0xFF09090B);
        btnSelect.setTextSize(16);
        btnSelect.setGravity(Gravity.CENTER);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFFF4F4F5);
        btnBg.setCornerRadius(10 * density);
        btnSelect.setBackground(btnBg);

        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * density));
        int btnMargin = (int) (12 * density);
        btnLp.setMargins(btnMargin, btnMargin, btnMargin, btnMargin);
        btnSelect.setLayoutParams(btnLp);
        btnSelect.setOnTouchListener(new ButtonPressAnimator());
        btnSelect.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null && currentDir != null) {
                        listener.onFolderSelected(currentDir.getAbsolutePath());
                    }
                    dismiss();
                }
            });
        dialogBox.addView(btnSelect);

        overlay.addView(dialogBox);
    }

    public void show() {
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView().findViewById(android.R.id.content);

        if (overlay.getParent() != null) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }

        // Blur
        Bitmap blurBitmap = BlurHelper.captureBlurAndDarken(activity, 25f, 180);
        if (blurBitmap != null) {
            ImageView blurBg = new ImageView(activity);
            blurBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            blurBg.setImageBitmap(blurBitmap);
            overlay.addView(blurBg, 0, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        root.addView(overlay, new FrameLayout.LayoutParams(
                         ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        String startPath = Environment.getExternalStorageDirectory().getAbsolutePath();
        navigateTo(new File(startPath));

        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(150).start();

        dialogBox.setScaleX(0.95f);
        dialogBox.setScaleY(0.95f);
        dialogBox.animate().scaleX(1f).scaleY(1f).setDuration(200)
            .setInterpolator(new DecelerateInterpolator()).start();
    }

    public void dismiss() {
        overlay.animate().alpha(0f).setDuration(200).withEndAction(new Runnable() {
                @Override
                public void run() {
                    overlay.setVisibility(View.GONE);
                    if (overlay.getParent() != null) {
                        ((ViewGroup) overlay.getParent()).removeView(overlay);
                    }
                }
            }).start();
    }

    private void navigateTo(File dir) {
        if (dir == null || !dir.canRead()) return;
        currentDir = dir;
        tvCurrentPath.setText(dir.getAbsolutePath());
        populateList(dir);
    }

    private void navigateUp() {
        if (currentDir == null) return;
        File parent = currentDir.getParentFile();
        if (parent != null && parent.canRead()) {
            navigateTo(parent);
        }
    }

    private void populateList(File dir) {
        final float density = activity.getResources().getDisplayMetrics().density;
        listContainer.removeAllViews();

        File[] children = dir.listFiles();
        if (children == null) return;

        List<File> folders = new ArrayList<>();
        for (File f : children) {
            if (f.isDirectory()) {
                folders.add(f);
            }
        }
        Collections.sort(folders, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });

        if (folders.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No subfolders");
            empty.setTextColor(0xFF52525B);
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, (int) (32 * density), 0, 0);
            listContainer.addView(empty);
            return;
        }

        for (final File folder : folders) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int rowPadH = (int) (16 * density);
            int rowPadV = (int) (12 * density);
            row.setPadding(rowPadH, rowPadV, rowPadH, rowPadV);
            row.setClickable(true);
            row.setFocusable(true);

            // ripple
            int[] rowAttrs = new int[]{android.R.attr.selectableItemBackground};
            android.content.res.TypedArray rowTa = activity.obtainStyledAttributes(rowAttrs);
            row.setBackground(rowTa.getDrawable(0));
            rowTa.recycle();

            TextView icon = new TextView(activity);
            icon.setText("\uD83D\uDCC1");
            icon.setTextSize(18);
            row.addView(icon);

            TextView name = new TextView(activity);
            name.setText(folder.getName());
            name.setTextColor(0xFFE4E4E7);
            name.setTextSize(16);
            name.setSingleLine(true);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nameLp.leftMargin = (int) (10 * density);
            name.setLayoutParams(nameLp);
            row.addView(name);

            TextView arrow = new TextView(activity);
            arrow.setText("›");
            arrow.setTextColor(0xFF52525B);
            arrow.setTextSize(20);
            row.addView(arrow);

            row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        navigateTo(folder);
                    }
                });

            listContainer.addView(row);

            View itemDiv = new View(activity);
            itemDiv.setBackgroundColor(0xFF1A1A1E);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density));
            divLp.leftMargin = (int) (46 * density);
            itemDiv.setLayoutParams(divLp);
            listContainer.addView(itemDiv);
        }
    }
}
