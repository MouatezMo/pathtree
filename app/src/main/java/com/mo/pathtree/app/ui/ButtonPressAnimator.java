package com.mo.pathtree.app.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class ButtonPressAnimator implements View.OnTouchListener {

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(100)
                    .setInterpolator(new DecelerateInterpolator()).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                v.animate().scaleX(1f).scaleY(1f).setDuration(150)
                    .setInterpolator(new DecelerateInterpolator()).start();
                break;
        }
        return false; // لا نستهلك الحدث حتى يعمل onClick أيضاً
    }
}
