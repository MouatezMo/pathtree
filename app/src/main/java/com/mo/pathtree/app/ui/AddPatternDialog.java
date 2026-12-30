package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AddPatternDialog {

    public interface OnPatternAddedListener {
        void onPatternAdded(String pattern);
    }

    private Activity activity;
    private FrameLayout overlay;
    private LinearLayout dialogBox;
    private EditText editInput;
    private OnPatternAddedListener listener;

    public AddPatternDialog(Activity activity, OnPatternAddedListener listener) {
        this.activity = activity;
        this.listener = listener;
        buildDialog();
    }

    private void buildDialog() {
        final float density = activity.getResources().getDisplayMetrics().density;

        // ── Overlay ──
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setVisibility(View.GONE);

        overlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });

        // ── Dialog Box ──
        dialogBox = new LinearLayout(activity);
        dialogBox.setOrientation(LinearLayout.VERTICAL);
        dialogBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { }
            });

        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(0xFF0C0C0E);
        dialogBg.setStroke((int) (1 * density), 0xFF27272A);
        dialogBg.setCornerRadius(32 * density);
        dialogBox.setBackground(dialogBg);

        int pad = (int) (20 * density);
        dialogBox.setPadding(pad, pad, pad, pad);

        FrameLayout.LayoutParams dialogLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogLp.gravity = Gravity.CENTER;
        dialogLp.leftMargin = (int) (32 * density);
        dialogLp.rightMargin = (int) (32 * density);
        dialogBox.setLayoutParams(dialogLp);

        // ── Title ──
        TextView title = new TextView(activity);
        title.setText("Add Exclude Pattern");
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(18);
        dialogBox.addView(title);

        // ── Description ──
        TextView desc = new TextView(activity);
        desc.setText("Enter a folder name or file extension");
        desc.setTextColor(0xFF52525B);
        desc.setTextSize(14);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = (int) (4 * density);
        desc.setLayoutParams(descLp);
        dialogBox.addView(desc);

        // ── Input ──
        editInput = new EditText(activity);
        editInput.setHint("e.g. .log, cache, dist");
        editInput.setTextColor(0xFFE4E4E7);
        editInput.setHintTextColor(0xFF52525B);
        editInput.setTextSize(16);
        editInput.setSingleLine(true);

        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(0xFF18181B);
        inputBg.setStroke((int) (1 * density), 0xFF27272A);
        inputBg.setCornerRadius(10 * density);
        editInput.setBackground(inputBg);

        int inputPad = (int) (12 * density);
        editInput.setPadding(inputPad, inputPad, inputPad, inputPad);

        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = (int) (16 * density);
        editInput.setLayoutParams(inputLp);
        dialogBox.addView(editInput);

        // ── Buttons Row ──
        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int) (16 * density);
        btnRow.setLayoutParams(rowLp);

        // Cancel
        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFFA1A1AA);
        btnCancel.setTextSize(16);
        int btnPad = (int) (12 * density);
        btnCancel.setPadding(btnPad, btnPad, btnPad, btnPad);
        // ripple
        int[] attrs = new int[]{android.R.attr.selectableItemBackgroundBorderless};
        android.content.res.TypedArray ta = activity.obtainStyledAttributes(attrs);
        btnCancel.setBackground(ta.getDrawable(0));
        ta.recycle();
        btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
        btnRow.addView(btnCancel);

        // Add
        TextView btnAdd = new TextView(activity);
        btnAdd.setText("Add");
        btnAdd.setTextColor(0xFF09090B);
        btnAdd.setTextSize(16);
        btnAdd.setGravity(Gravity.CENTER);

        GradientDrawable addBg = new GradientDrawable();
        addBg.setColor(0xFFF4F4F5);
        addBg.setCornerRadius(8 * density);
        btnAdd.setBackground(addBg);
        btnAdd.setPadding(btnPad * 2, btnPad, btnPad * 2, btnPad);

        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addLp.leftMargin = (int) (8 * density);
        btnAdd.setLayoutParams(addLp);

        btnAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String pattern = editInput.getText().toString().trim();
                    if (!pattern.isEmpty() && listener != null) {
                        listener.onPatternAdded(pattern);
                    }
                    dismiss();
                }
            });
        btnRow.addView(btnAdd);

        dialogBox.addView(btnRow);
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

        editInput.setText("");
        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(150).start();

        dialogBox.setScaleX(0.95f);
        dialogBox.setScaleY(0.95f);
        dialogBox.animate().scaleX(1f).scaleY(1f).setDuration(200)
            .setInterpolator(new DecelerateInterpolator()).start();

        editInput.requestFocus();
        editInput.postDelayed(new Runnable() {
                @Override
                public void run() {
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(editInput, 0);
                }
            }, 300);
    }

    public void dismiss() {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(editInput.getWindowToken(), 0);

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
}
