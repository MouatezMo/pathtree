package com.mo.pathtree.app.core;

import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class PathScanner {

    public interface ScanCallback {
        void onProgress(int scannedCount, String currentPath);
        void onComplete(PathNode rootNode);
        void onError(String message);
    }

    private Set<String> excludePatterns;
    private boolean includeHidden;
    private Handler mainHandler;
    private volatile boolean cancelled = false;
    private int scannedCount = 0;

    public PathScanner() {
        excludePatterns = new HashSet<>();
        includeHidden = false;
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void setExcludePatterns(Set<String> patterns) {
        this.excludePatterns = patterns;
    }

    public void setIncludeHidden(boolean include) {
        this.includeHidden = include;
    }

    public void cancel() {
        cancelled = true;
    }

    /**
     * يبدأ المسح في thread منفصل
     */
    public void scan(final String path, final ScanCallback callback) {
        cancelled = false;
        scannedCount = 0;

        new Thread(new Runnable() {
                @Override
                public void run() {
                    final File root = new File(path);

                    if (!root.exists()) {
                        postError(callback, "Path does not exist: " + path);
                        return;
                    }

                    if (!root.canRead()) {
                        postError(callback, "Cannot read: " + path);
                        return;
                    }

                    // عدّ أولاً لمعرفة الإجمالي
                    final int total = countItems(root);

                    final PathNode rootNode = scanDirectory(root, callback, total);

                    if (!cancelled) {
                        mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    callback.onComplete(rootNode);
                                }
                            });
                    }
                }
            }).start();
    }

    private int countItems(File dir) {
        int count = 1;
        if (dir.isDirectory() && dir.canRead()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (cancelled) break;
                    if (!includeHidden && child.getName().startsWith(".")) continue;
                    if (shouldExclude(child.getName())) continue;
                    count += countItems(child);
                }
            }
        }
        return count;
    }

    private PathNode scanDirectory(File file, final ScanCallback callback, final int total) {
        if (cancelled) return null;

        scannedCount++;

        if (scannedCount % 5 == 0 || scannedCount == total) {
            final int count = scannedCount;
            final String currentPath = file.getAbsolutePath();
            final float progress = total > 0 ? (float) count / total : 0;
            mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onProgress(count, currentPath);
                    }
                });
        }

        boolean isDir = file.isDirectory();
        PathNode node = new PathNode(file.getName(), isDir, file.getAbsolutePath());

        if (isDir && file.canRead()) {
            File[] children = file.listFiles();
            if (children != null) {
                java.util.List<File> sorted = new java.util.ArrayList<>(java.util.Arrays.asList(children));
                java.util.Collections.sort(sorted, new java.util.Comparator<File>() {
                        @Override
                        public int compare(File a, File b) {
                            if (a.isDirectory() && !b.isDirectory()) return -1;
                            if (!a.isDirectory() && b.isDirectory()) return 1;
                            return a.getName().compareToIgnoreCase(b.getName());
                        }
                    });

                for (File child : sorted) {
                    if (cancelled) break;
                    if (!includeHidden && child.getName().startsWith(".")) continue;
                    if (shouldExclude(child.getName())) continue;
                    PathNode childNode = scanDirectory(child, callback, total);
                    if (childNode != null) {
                        node.addChild(childNode);
                    }
                }
            }
        }

        return node;
    }

    private boolean shouldExclude(String name) {
        for (String pattern : excludePatterns) {
            if (name.equals(pattern)) return true;
            // دعم بسيط للامتدادات مثل ".log"
            if (pattern.startsWith(".") && name.endsWith(pattern)) return true;
        }
        return false;
    }

    private void postError(final ScanCallback callback, final String message) {
        mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    callback.onError(message);
                }
            });
    }

    // ── PathNode: كلاس داخلي لتمثيل بنية الشجرة ──
    public static class PathNode {
        private String name;
        private boolean isDirectory;
        private String absolutePath;
        private List<PathNode> children;
        private boolean pruned = false;

        public PathNode(String name, boolean isDirectory, String absolutePath) {
            this.name = name;
            this.isDirectory = isDirectory;
            this.absolutePath = absolutePath;
            this.children = new ArrayList<>();
        }

        public void addChild(PathNode child) {
            children.add(child);
        }

        public String getName() { return name; }
        public boolean isDirectory() { return isDirectory; }
        public String getAbsolutePath() { return absolutePath; }
        public List<PathNode> getChildren() { return children; }

        public boolean isPruned() { return pruned; }
        public void setPruned(boolean pruned) { this.pruned = pruned; }

        public int getTotalCount() {
            int count = 1;
            for (PathNode child : children) {
                count += child.getTotalCount();
            }
            return count;
        }
    }
}
