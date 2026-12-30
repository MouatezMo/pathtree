package com.mo.pathtree.app.ui;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mo.pathtree.app.core.PathScanner;
import com.mo.pathtree.app.model.TreeLineData;

import java.util.ArrayList;
import java.util.List;

public class TreeListAdapter {

    public interface OnItemPrunedListener {
        void onItemPruned();
    }

    private Context context;
    private LinearLayout container;
    private List<TreeLineData> lines;
    private List<View> lineViews;
    private Typeface monoFont;
    private OnItemPrunedListener listener;
    private float density;
    private boolean isAnimating = false;

    private int textColor = 0xFFF4F4F5;
    private int connectorColor = 0xFF71717A;
    private int prunedTextColor = 0xFF52525B;
    private int prunedLabelColor = 0xFF3F3F46;

    public TreeListAdapter(Context context, LinearLayout container) {
        this.context = context;
        this.container = container;
        this.lines = new ArrayList<>();
        this.lineViews = new ArrayList<>();
        this.density = context.getResources().getDisplayMetrics().density;
    }

    public void setMonoFont(Typeface font) {
        this.monoFont = font;
    }

    public void setOnItemPrunedListener(OnItemPrunedListener listener) {
        this.listener = listener;
    }

    public void setLines(List<TreeLineData> newLines) {
        this.lines = new ArrayList<>(newLines);
        rebuildAll();
    }

    private void rebuildAll() {
        container.removeAllViews();
        lineViews.clear();

        for (int i = 0; i < lines.size(); i++) {
            View row = createRow(lines.get(i), i);
            lineViews.add(row);
            container.addView(row);
        }
    }

    private View createRow(final TreeLineData line, final int index) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Prefix + connector
        String prefixText = "";
        if (line.isRoot()) {
            prefixText = "";
        } else {
            prefixText = line.getPrefix() + line.getConnector();
        }

        if (!prefixText.isEmpty()) {
            TextView tvPrefix = new TextView(context);
            tvPrefix.setText(prefixText);
            tvPrefix.setTextColor(connectorColor);
            tvPrefix.setTextSize(14);
            tvPrefix.setIncludeFontPadding(false);
            tvPrefix.setLineSpacing(0, 1.0f);
            if (monoFont != null) tvPrefix.setTypeface(monoFont);
            row.addView(tvPrefix);
        }

        // Icon + Name
        final TextView tvName = new TextView(context);
        tvName.setText(line.getIcon() + line.getName());
        tvName.setTextColor(textColor);
        tvName.setTextSize(14);
        tvName.setIncludeFontPadding(false);
        tvName.setLineSpacing(0, 1.0f);
        if (monoFont != null) tvName.setTypeface(monoFont);
        tvName.setTag("name");
        row.addView(tvName);

        // Long press لغير الجذر
        if (!line.isRoot()) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        onItemLongPressed(line, index);
                        return true;
                    }
                });
        }

        return row;
    }

    private void onItemLongPressed(TreeLineData line, int index) {
        if (isAnimating) return;
        isAnimating = true;
        final PathScanner.PathNode node = line.getNode();

        if (node.isPruned()) {
            // ── إعادة (Undo) ──
            undoPrune(node, index);
        } else {
            // ── استبعاد ──
            pruneNode(node, index);
        }
    }

    // ══════════════════════════════════
    //  استبعاد
    // ══════════════════════════════════
    private void pruneNode(final PathScanner.PathNode node, int index) {
        node.setPruned(true);

        if (node.isDirectory()) {
            // مجلد: شطب المجلد + إخفاء كل الأبناء بأنيميشن
            pruneAllDescendants(node);
            List<Integer> childIndices = findDescendantIndices(index);
            animateRemoveIndices(childIndices, new Runnable() {
                    @Override
                    public void run() {
                        // حذف من lines و container
                        removeIndicesFromData(findDescendantIndicesFromLines(node));
                        applyPrunedStyleAtCurrentIndex(node);
                        notifyChanged();
                        isAnimating = false;
                    }
                });
        } else {
            // ملف: شطب فقط
            applyPrunedStyleAtCurrentIndex(node);
            notifyChanged();
            isAnimating = false;
        }
    }

    private void pruneAllDescendants(PathScanner.PathNode node) {
        for (PathScanner.PathNode child : node.getChildren()) {
            child.setPruned(true);
            if (child.isDirectory()) {
                pruneAllDescendants(child);
            }
        }
    }

    private List<Integer> findDescendantIndices(int parentIndex) {
        List<Integer> result = new ArrayList<>();
        if (parentIndex < 0 || parentIndex >= lines.size()) return result;

        PathScanner.PathNode parentNode = lines.get(parentIndex).getNode();
        List<PathScanner.PathNode> descendants = new ArrayList<>();
        collectAllDescendants(parentNode, descendants);

        for (int i = parentIndex + 1; i < lines.size(); i++) {
            if (descendants.contains(lines.get(i).getNode())) {
                result.add(i);
            }
        }
        return result;
    }

    private List<Integer> findDescendantIndicesFromLines(PathScanner.PathNode parentNode) {
        List<Integer> result = new ArrayList<>();
        List<PathScanner.PathNode> descendants = new ArrayList<>();
        collectAllDescendants(parentNode, descendants);

        for (int i = 0; i < lines.size(); i++) {
            if (descendants.contains(lines.get(i).getNode())) {
                result.add(i);
            }
        }
        return result;
    }

    private void collectAllDescendants(PathScanner.PathNode node, List<PathScanner.PathNode> result) {
        for (PathScanner.PathNode child : node.getChildren()) {
            result.add(child);
            if (child.isDirectory()) {
                collectAllDescendants(child, result);
            }
        }
    }

    private void animateRemoveIndices(final List<Integer> indices, final Runnable onComplete) {
        if (indices.isEmpty()) {
            onComplete.run();
            return;
        }

        final int total = indices.size();
        final int[] completed = {0};

        // حساب الزمن الكلي: لا يتجاوز 900ms مهما كان العدد
        int totalTime = Math.min(total * 30, 900);
        final int perDelay = total > 1 ? totalTime / total : 0;

        // مدة الأنيميشن لكل عنصر: أقل كلما زاد العدد
        final int fadeDuration = total <= 10 ? 200 : total <= 30 ? 140 : 80;
        final int collapseDuration = total <= 10 ? 140 : total <= 30 ? 90 : 50;

        for (int k = 0; k < total; k++) {
            int idx = indices.get(k);
            if (idx >= lineViews.size()) {
                completed[0]++;
                if (completed[0] >= total) onComplete.run();
                continue;
            }

            final View v = lineViews.get(idx);
            int delay = k * perDelay;
            final int fDur = fadeDuration;
            final int cDur = collapseDuration;

            v.animate()
                .alpha(0f)
                .translationX(-15 * density)
                .setStartDelay(delay)
                .setDuration(fDur)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        final int h = v.getHeight();
                        if (h <= 0) {
                            completed[0]++;
                            if (completed[0] >= total) onComplete.run();
                            return;
                        }
                        ValueAnimator ha = ValueAnimator.ofInt(h, 0);
                        ha.setDuration(cDur);
                        ha.setInterpolator(new DecelerateInterpolator());
                        ha.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                                @Override
                                public void onAnimationUpdate(ValueAnimator anim) {
                                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                                    lp.height = (int) anim.getAnimatedValue();
                                    v.setLayoutParams(lp);
                                }
                            });
                        ha.addListener(new AnimatorListenerAdapter() {
                                @Override
                                public void onAnimationEnd(Animator anim) {
                                    completed[0]++;
                                    if (completed[0] >= total) {
                                        onComplete.run();
                                    }
                                }
                            });
                        ha.start();
                    }
                })
                .start();
        }
    }

    private void removeIndicesFromData(List<Integer> indices) {
        // حذف من الأكبر للأصغر لتجنب تغير الفهارس
        List<Integer> sorted = new ArrayList<>(indices);
        java.util.Collections.sort(sorted, java.util.Collections.reverseOrder());

        for (int idx : sorted) {
            if (idx < lines.size()) {
                lines.remove(idx);
            }
            if (idx < lineViews.size()) {
                container.removeView(lineViews.get(idx));
                lineViews.remove(idx);
            }
        }
    }

    private void applyPrunedStyleAtCurrentIndex(PathScanner.PathNode node) {
        int idx = findIndexByNode(node);
        if (idx < 0 || idx >= lineViews.size()) return;

        View row = lineViews.get(idx);
        if (!(row instanceof LinearLayout)) return;

        LinearLayout ll = (LinearLayout) row;

        // تغيير ألوان + شطب
        for (int i = 0; i < ll.getChildCount(); i++) {
            View child = ll.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                if ("name".equals(tv.getTag())) {
                    tv.setPaintFlags(tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    tv.setTextColor(prunedTextColor);
                } else {
                    tv.setTextColor(prunedTextColor);
                }
            }
        }

        // إضافة (pruned) إن لم تكن موجودة
        boolean hasPrunedLabel = false;
        for (int i = 0; i < ll.getChildCount(); i++) {
            if ("pruned_label".equals(ll.getChildAt(i).getTag())) {
                hasPrunedLabel = true;
                break;
            }
        }
        if (!hasPrunedLabel) {
            TextView label = new TextView(context);
            label.setText(" (pruned)");
            label.setTextColor(prunedLabelColor);
            label.setTextSize(11);
            label.setIncludeFontPadding(false);
            if (monoFont != null) label.setTypeface(monoFont, Typeface.ITALIC);
            label.setTag("pruned_label");
            ll.addView(label);
        }

        // أنيميشن شفافية
        row.animate().alpha(0.5f).setDuration(250).start();
    }

    // ══════════════════════════════════
    //  إعادة (Undo)
    // ══════════════════════════════════
    private void undoPrune(PathScanner.PathNode node, int currentIndex) {
        node.setPruned(false);

        // 1. إعادة الستايل (إزالة الشطب)
        removePrunedStyle(currentIndex);

        if (node.isDirectory()) {
            // 2. حالة المجلد: إعادة بناء الأبناء مع أنميشن
            unpruneDirectChildren(node);
            List<TreeLineData> childLines = new ArrayList<>();
            TreeLineData parentLine = lines.get(currentIndex);
            rebuildChildLines(node, parentLine, childLines);

            int insertAt = currentIndex + 1;
            int totalUndo = childLines.size();
            int undoDelay = Math.min(totalUndo * 30, 900);
            int perUndoDelay = totalUndo > 1 ? undoDelay / totalUndo : 0;

            for (int i = 0; i < childLines.size(); i++) {
                TreeLineData cl = childLines.get(i);
                lines.add(insertAt + i, cl);
                View row = createRow(cl, insertAt + i);
                lineViews.add(insertAt + i, row);
                container.addView(row, insertAt + i);

                row.setAlpha(0f);
                row.setTranslationX(-15 * density);
                row.animate()
                    .alpha(1f)
                    .translationX(0f)
                    .setStartDelay(i * perUndoDelay)
                    .setDuration(totalUndo <= 10 ? 200 : 100)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            }

            // قفل الحالة حتى ينتهي أنميشن الأبناء
            container.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        isAnimating = false;
                    }
                }, Math.min(totalUndo * 30, 900) + 250);

        } else {
            // 3. حالة الملف: لا يوجد أنميشن أبناء، افتح القفل فوراً
            isAnimating = false;
        }

        notifyChanged();
    }
    

    private void unpruneDirectChildren(PathScanner.PathNode node) {
        for (PathScanner.PathNode child : node.getChildren()) {
            child.setPruned(false);
            if (child.isDirectory()) {
                unpruneDirectChildren(child);
            }
        }
    }

    private void rebuildChildLines(PathScanner.PathNode parentNode, TreeLineData parentLine,
                                   List<TreeLineData> result) {
        String CONNECTOR_BRANCH = "├── ";
        String CONNECTOR_LAST   = "└── ";
        String CONNECTOR_PIPE   = "│   ";
        String CONNECTOR_SPACE  = "    ";
        String ICON_FOLDER = "\uD83D\uDCC1 ";
        String ICON_FILE   = "\uD83D\uDCC4 ";
        String LTR_MARK    = "\u200E";

        List<PathScanner.PathNode> children = parentNode.getChildren();
        String basePrefix;

        if (parentLine.isRoot()) {
            basePrefix = "";
        } else {
            // حساب prefix للأبناء بناءً على parent
            boolean parentIsLast = parentLine.getConnector().equals(CONNECTOR_LAST);
            basePrefix = parentLine.getPrefix() + (parentIsLast ? CONNECTOR_SPACE : CONNECTOR_PIPE);
        }

        for (int i = 0; i < children.size(); i++) {
            PathScanner.PathNode child = children.get(i);
            boolean isLast = (i == children.size() - 1);
            String connector = isLast ? CONNECTOR_LAST : CONNECTOR_BRANCH;
            String icon = child.isDirectory() ? ICON_FOLDER : ICON_FILE;
            String displayText = LTR_MARK + basePrefix + connector + icon + child.getName();

            TreeLineData lineData = new TreeLineData(
                displayText, basePrefix, connector, icon, child.getName(), child, false);
            result.add(lineData);

            if (child.isDirectory() && !child.getChildren().isEmpty()) {
                rebuildChildLines(child, lineData, result);
            }
        }
    }

    private void removePrunedStyle(int index) {
        if (index < 0 || index >= lineViews.size()) return;
        View row = lineViews.get(index);
        if (!(row instanceof LinearLayout)) return;

        LinearLayout ll = (LinearLayout) row;

        // إزالة الشطب واستعادة الألوان
        List<View> toRemove = new ArrayList<>();
        for (int i = 0; i < ll.getChildCount(); i++) {
            View child = ll.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                if ("pruned_label".equals(tv.getTag())) {
                    toRemove.add(tv);
                } else if ("name".equals(tv.getTag())) {
                    tv.setPaintFlags(tv.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                    tv.setTextColor(textColor);
                } else {
                    tv.setTextColor(connectorColor);
                }
            }
        }
        for (View v : toRemove) {
            ll.removeView(v);
        }

        // استعادة الشفافية
        row.animate().alpha(1f).setDuration(200).start();

        // إعادة long press
        final int idx = index;
        final TreeLineData line = lines.get(index);
        row.setClickable(true);
        row.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    onItemLongPressed(line, findIndexByNode(line.getNode()));
                    return true;
                }
            });
    }

    // ══════════════════════════════════
    //  أدوات مساعدة
    // ══════════════════════════════════
    private int findIndexByNode(PathScanner.PathNode node) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getNode() == node) return i;
        }
        return -1;
    }

    private void notifyChanged() {
        // تحديث فهارس long press
        for (int i = 0; i < lines.size(); i++) {
            final int idx = i;
            final TreeLineData line = lines.get(i);
            if (!line.isRoot() && i < lineViews.size()) {
                lineViews.get(i).setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            onItemLongPressed(line, findIndexByNode(line.getNode()));
                            return true;
                        }
                    });
            }
        }

        if (listener != null) {
            listener.onItemPruned();
        }
    }

    /**
     * نص الشجرة للنسخ — يعرض العناصر المرئية فقط
     **/
    public String getTreeText() {
        StringBuilder sb = new StringBuilder();
        for (TreeLineData line : lines) {
            if (!line.getNode().isPruned()) {
                sb.append(line.getDisplayText()).append("\n");
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }
}
