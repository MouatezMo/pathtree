package com.mo.pathtree.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;

public class CustomToggle extends View {

    private boolean isOn = false;
    private float thumbPosition = 0f; // 0 = off (left), 1 = on (right)

    private Paint trackPaint;
    private Paint thumbPaint;
    private RectF trackRect;

    private int trackColorOff = 0xFF27272A;
    private int trackColorOn = 0xFFF4F4F5;
    private int thumbColorOff = 0xFF71717A;
    private int thumbColorOn = 0xFF09090B;

    private OnToggleChangedListener listener;

    public interface OnToggleChangedListener {
        void onToggleChanged(boolean isOn);
    }

    public CustomToggle(Context context) {
        super(context);
        init();
    }

    public CustomToggle(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CustomToggle(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackRect = new RectF();

        setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggle();
                }
            });
    }

    public void setOnToggleChangedListener(OnToggleChangedListener listener) {
        this.listener = listener;
    }

    public boolean isOn() {
        return isOn;
    }

    public void setOn(boolean on, boolean animate) {
        if (this.isOn == on) return;
        this.isOn = on;
        if (animate) {
            animateThumb(on ? 1f : 0f);
        } else {
            thumbPosition = on ? 1f : 0f;
            invalidate();
        }
    }

    public void toggle() {
        isOn = !isOn;
        animateThumb(isOn ? 1f : 0f);
        if (listener != null) {
            listener.onToggleChanged(isOn);
        }
    }

    private void animateThumb(float target) {
        ValueAnimator animator = ValueAnimator.ofFloat(thumbPosition, target);
        animator.setDuration(200);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    thumbPosition = (float) animation.getAnimatedValue();
                    invalidate();
                }
            });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float density = getResources().getDisplayMetrics().density;
        int w = (int) (40 * density);
        int h = (int) (24 * density);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        float density = getResources().getDisplayMetrics().density;
        float padding = 2 * density;
        float thumbDiameter = h - (padding * 2); // الكرة تلمس الحواف تقريباً
        float borderWidth = 0.5f * density;

        // Interpolate track color
        int trackColor = interpolateColor(trackColorOff, trackColorOn, thumbPosition);
        trackPaint.setColor(trackColor);

        // Draw track
        float trackRadius = h / 2f;
        trackRect.set(0, 0, w, h);
        canvas.drawRoundRect(trackRect, trackRadius, trackRadius, trackPaint);

        // Draw track border
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderWidth);
        borderPaint.setColor(0x40FFFFFF); // أبيض خفيف
        RectF borderRect = new RectF(borderWidth / 2, borderWidth / 2,
                                     w - borderWidth / 2, h - borderWidth / 2);
        canvas.drawRoundRect(borderRect, trackRadius, trackRadius, borderPaint);

        // Interpolate thumb color
        int thumbColor = interpolateColor(thumbColorOff, thumbColorOn, thumbPosition);
        thumbPaint.setColor(thumbColor);

        // Calculate thumb position
        float thumbRadius = thumbDiameter / 2f;
        float thumbTotalTravel = w - padding * 2 - thumbDiameter;
        float thumbX = padding + thumbRadius + (thumbTotalTravel * thumbPosition);
        float thumbY = h / 2f;

        canvas.drawCircle(thumbX, thumbY, thumbRadius, thumbPaint);
    }

    private int interpolateColor(int colorFrom, int colorTo, float fraction) {
        int aFrom = (colorFrom >> 24) & 0xFF;
        int rFrom = (colorFrom >> 16) & 0xFF;
        int gFrom = (colorFrom >> 8) & 0xFF;
        int bFrom = colorFrom & 0xFF;

        int aTo = (colorTo >> 24) & 0xFF;
        int rTo = (colorTo >> 16) & 0xFF;
        int gTo = (colorTo >> 8) & 0xFF;
        int bTo = colorTo & 0xFF;

        int a = aFrom + (int) ((aTo - aFrom) * fraction);
        int r = rFrom + (int) ((rTo - rFrom) * fraction);
        int g = gFrom + (int) ((gTo - gFrom) * fraction);
        int b = bFrom + (int) ((bTo - bFrom) * fraction);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
