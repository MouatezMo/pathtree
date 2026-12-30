package com.mo.pathtree.app.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public class FlowLayout extends ViewGroup {

    private int horizontalSpacing = 8;
    private int verticalSpacing = 8;

    public FlowLayout(Context context) {
        super(context);
        init();
    }

    public FlowLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FlowLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;
        horizontalSpacing = (int) (8 * density);
        verticalSpacing = (int) (8 * density);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);

        int width = widthMode == MeasureSpec.UNSPECIFIED ? Integer.MAX_VALUE : widthSize;
        int paddingLeft = getPaddingLeft();
        int paddingRight = getPaddingRight();
        int paddingTop = getPaddingTop();
        int paddingBottom = getPaddingBottom();

        int availableWidth = width - paddingLeft - paddingRight;
        int x = 0;
        int y = 0;
        int rowHeight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;

            child.measure(
                MeasureSpec.makeMeasureSpec(availableWidth, MeasureSpec.AT_MOST),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            );

            int childWidth = child.getMeasuredWidth();
            int childHeight = child.getMeasuredHeight();

            if (x + childWidth > availableWidth && x > 0) {
                x = 0;
                y += rowHeight + verticalSpacing;
                rowHeight = 0;
            }

            x += childWidth + horizontalSpacing;
            rowHeight = Math.max(rowHeight, childHeight);
        }

        int totalHeight = y + rowHeight + paddingTop + paddingBottom;
        setMeasuredDimension(
            widthMode == MeasureSpec.UNSPECIFIED ? x + paddingLeft + paddingRight : widthSize,
            totalHeight
        );
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int paddingLeft = getPaddingLeft();
        int availableWidth = r - l - paddingLeft - getPaddingRight();

        int x = 0;
        int y = getPaddingTop();
        int rowHeight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;

            int childWidth = child.getMeasuredWidth();
            int childHeight = child.getMeasuredHeight();

            if (x + childWidth > availableWidth && x > 0) {
                x = 0;
                y += rowHeight + verticalSpacing;
                rowHeight = 0;
            }

            child.layout(
                paddingLeft + x,
                y,
                paddingLeft + x + childWidth,
                y + childHeight
            );

            x += childWidth + horizontalSpacing;
            rowHeight = Math.max(rowHeight, childHeight);
        }
    }
}
