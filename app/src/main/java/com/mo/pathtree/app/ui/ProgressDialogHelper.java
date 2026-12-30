package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ProgressDialogHelper {

    private FrameLayout overlay;
    private LinearLayout dialogBox;
    private TextView tvTitle;
    private TextView tvPath;
    private View progressFill;
    private SpinnerView spinner;
    private ImageView blurBackground;
    private Activity activity;
    private boolean showing = false;
    private int progressContainerWidth = 0;
    private ValueAnimator currentProgressAnim;

    public ProgressDialogHelper(Activity activity) {
        this.activity = activity;
        buildDialog();
    }

    public boolean isShowing() {
        return showing;
    }

    private void buildDialog() {
        final float density = activity.getResources().getDisplayMetrics().density;

        // ── Overlay ──
        overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setVisibility(View.GONE);
        overlay.setClickable(true);

        // ── Dialog Box ──
        dialogBox = new LinearLayout(activity);
        dialogBox.setOrientation(LinearLayout.VERTICAL);
        dialogBox.setGravity(Gravity.CENTER_HORIZONTAL);

        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(0xFF0C0C0E);
        dialogBg.setStroke((int) (1 * density), 0xFF27272A);
        dialogBg.setCornerRadius(32 * density);
        dialogBox.setBackground(dialogBg);

        int padH = (int) (24 * density);
        int padV = (int) (24 * density);
        dialogBox.setPadding(padH, padV, padH, padV);

        FrameLayout.LayoutParams dialogLp = new FrameLayout.LayoutParams(
            (int) (260 * density), ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogLp.gravity = Gravity.CENTER;
        dialogBox.setLayoutParams(dialogLp);

        // ── Spinner ──
        spinner = new SpinnerView(activity);
        LinearLayout.LayoutParams spinnerLp = new LinearLayout.LayoutParams(
            (int) (40 * density), (int) (40 * density));
        spinnerLp.gravity = Gravity.CENTER_HORIZONTAL;
        spinner.setLayoutParams(spinnerLp);
        dialogBox.addView(spinner);

        // ── Title ──
        tvTitle = new TextView(activity);
        tvTitle.setText("Scanning directory");
        tvTitle.setTextColor(0xFFF4F4F5);
        tvTitle.setTextSize(16);
        tvTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = (int) (20 * density);
        titleLp.gravity = Gravity.CENTER_HORIZONTAL;
        tvTitle.setLayoutParams(titleLp);
        dialogBox.addView(tvTitle);

        // ── Path ──
        tvPath = new TextView(activity);
        tvPath.setTextColor(0xFF52525B);
        tvPath.setTextSize(12);
        tvPath.setGravity(Gravity.CENTER);
        tvPath.setSingleLine(true);
        LinearLayout.LayoutParams pathLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pathLp.topMargin = (int) (4 * density);
        tvPath.setLayoutParams(pathLp);
        dialogBox.addView(tvPath);

        // ── Progress Bar ──
        final FrameLayout progressContainer = new FrameLayout(activity);
        LinearLayout.LayoutParams progressContLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (int) (4 * density));
        progressContLp.topMargin = (int) (16 * density);
        progressContainer.setLayoutParams(progressContLp);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(0xFF18181B);
        trackBg.setCornerRadius(2 * density);
        progressContainer.setBackground(trackBg);

        progressFill = new View(activity);
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setColor(0xFFD4D4D8);
        fillBg.setCornerRadius(2 * density);
        progressFill.setBackground(fillBg);
        FrameLayout.LayoutParams fillLp = new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
        progressFill.setLayoutParams(fillLp);
        progressContainer.addView(progressFill);

        // حفظ العرض بعد layout
        progressContainer.post(new Runnable() {
                @Override
                public void run() {
                    progressContainerWidth = progressContainer.getWidth();
                }
            });

        dialogBox.addView(progressContainer);
        overlay.addView(dialogBox);
    }

    public void show(String path) {
        showing = true;
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView().findViewById(android.R.id.content);

        if (overlay.getParent() != null) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }

        // Blur
        Bitmap blurBitmap = BlurHelper.captureBlurAndDarken(activity, 25f, 180);
        // إزالة blur سابق
        if (blurBackground != null && blurBackground.getParent() != null) {
            overlay.removeView(blurBackground);
        }
        if (blurBitmap != null) {
            blurBackground = new ImageView(activity);
            blurBackground.setScaleType(ImageView.ScaleType.CENTER_CROP);
            blurBackground.setImageBitmap(blurBitmap);
            overlay.addView(blurBackground, 0, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        root.addView(overlay, new FrameLayout.LayoutParams(
                         ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvPath.setText(path);
        resetProgress();
        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(150).start();

        dialogBox.setScaleX(0.95f);
        dialogBox.setScaleY(0.95f);
        dialogBox.animate().scaleX(1f).scaleY(1f).setDuration(250)
            .setInterpolator(new DecelerateInterpolator()).start();

        spinner.startSpinning();
    }

    public void updateProgress(float fraction) {
        if (progressContainerWidth <= 0) {
            // حاول الحصول على العرض
            View parent = (View) progressFill.getParent();
            if (parent != null) progressContainerWidth = parent.getWidth();
        }
        if (progressContainerWidth <= 0) return;

        int targetWidth = (int) (progressContainerWidth * Math.min(fraction, 1f));

        if (currentProgressAnim != null && currentProgressAnim.isRunning()) {
            currentProgressAnim.cancel();
        }

        final ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
        int currentWidth = lp.width;

        currentProgressAnim = ValueAnimator.ofInt(currentWidth, targetWidth);
        currentProgressAnim.setDuration(300);
        currentProgressAnim.setInterpolator(new DecelerateInterpolator());
        currentProgressAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    lp.width = (int) animation.getAnimatedValue();
                    progressFill.setLayoutParams(lp);
                }
            });
        currentProgressAnim.start();
    }

    public void dismiss() {
        showing = false;
        if (currentProgressAnim != null) {
            currentProgressAnim.cancel();
        }
        spinner.stopSpinning();
        overlay.animate().alpha(0f).setDuration(200).withEndAction(new Runnable() {
                @Override
                public void run() {
                    overlay.setVisibility(View.GONE);
                    if (overlay.getParent() != null) {
                        ((ViewGroup) overlay.getParent()).removeView(overlay);
                    }
                    if (blurBackground != null && blurBackground.getParent() != null) {
                        overlay.removeView(blurBackground);
                        blurBackground = null;
                    }
                }
            }).start();
    }

    private void resetProgress() {
        if (currentProgressAnim != null) currentProgressAnim.cancel();
        ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
        lp.width = 0;
        progressFill.setLayoutParams(lp);
    }

    // ── Spinner ──
    public static class SpinnerView extends View {
        private Paint trackPaint;
        private Paint arcPaint;
        private RectF arcRect;
        private float rotation = 0f;
        private ValueAnimator animator;

        public SpinnerView(android.content.Context context) {
            super(context);
            init();
        }

        private void init() {
            trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setColor(0xFF27272A);

            arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setColor(0xFFD4D4D8);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);

            arcRect = new RectF();
        }

        public void startSpinning() {
            if (animator != null && animator.isRunning()) return;
            animator = ValueAnimator.ofFloat(0f, 360f);
            animator.setDuration(1000);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        rotation = (float) animation.getAnimatedValue();
                        invalidate();
                    }
                });
            animator.start();
        }

        public void stopSpinning() {
            if (animator != null) { animator.cancel(); animator = null; }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float strokeWidth = 2 * density;
            trackPaint.setStrokeWidth(strokeWidth);
            arcPaint.setStrokeWidth(strokeWidth);
            float padding = strokeWidth;
            arcRect.set(padding, padding, getWidth() - padding, getHeight() - padding);
            canvas.drawOval(arcRect, trackPaint);
            canvas.save();
            canvas.rotate(rotation, getWidth() / 2f, getHeight() / 2f);
            canvas.drawArc(arcRect, 0, 270, false, arcPaint);
            canvas.restore();
        }
    }
}
