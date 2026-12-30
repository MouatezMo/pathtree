package com.mo.pathtree.app.core;

import com.mo.pathtree.app.model.TreeLineData;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TreeGenerator {

    private static final String CONNECTOR_BRANCH = "├── ";
    private static final String CONNECTOR_LAST   = "└── ";
    private static final String CONNECTOR_PIPE   = "│   ";
    private static final String CONNECTOR_SPACE  = "    ";
    private static final String ICON_FOLDER = "\uD83D\uDCC1 ";
    private static final String ICON_FILE   = "\uD83D\uDCC4 ";
    private static final String LTR_MARK    = "\u200E";

    private int fileCount = 0;
    private int folderCount = 0;
    private List<TreeLineData> lineDataList;

    public String generate(PathScanner.PathNode root) {
        if (root == null) return "";
        fileCount = 0;
        folderCount = 0;
        lineDataList = new ArrayList<>();

        StringBuilder sb = new StringBuilder();
        String rootLine = LTR_MARK + ICON_FOLDER + root.getName();
        sb.append(rootLine).append("\n");
        folderCount++;

        lineDataList.add(new TreeLineData(rootLine, "", "", ICON_FOLDER, root.getName(), root, true));

        buildTree(root, sb, "");

        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    private void buildTree(PathScanner.PathNode node, StringBuilder sb, String prefix) {
        List<PathScanner.PathNode> children = node.getChildren();
        for (int i = 0; i < children.size(); i++) {
            PathScanner.PathNode child = children.get(i);
            if (child.isPruned()) continue;
            boolean isLast = isLastVisible(children, i);

            String connector = isLast ? CONNECTOR_LAST : CONNECTOR_BRANCH;
            String icon = child.isDirectory() ? ICON_FOLDER : ICON_FILE;
            String line = LTR_MARK + prefix + connector + icon + child.getName();

            sb.append(line).append("\n");

            lineDataList.add(new TreeLineData(line, prefix, connector, icon, child.getName(), child, false));

            if (child.isDirectory()) {
                folderCount++;
                if (!child.getChildren().isEmpty()) {
                    String childPrefix = prefix + (isLast ? CONNECTOR_SPACE : CONNECTOR_PIPE);
                    buildTree(child, sb, childPrefix);
                }
            } else {
                fileCount++;
            }
        }
    }

    private boolean isLastVisible(List<PathScanner.PathNode> children, int index) {
        for (int i = index + 1; i < children.size(); i++) {
            if (!children.get(i).isPruned()) return false;
        }
        return true;
    }

    public List<TreeLineData> getLineDataList() { return lineDataList; }
    public int getFileCount() { return fileCount; }
    public int getFolderCount() { return folderCount; }

    public static long calculateDirSize(File dir) {
        long size = 0;
        if (dir == null || !dir.exists()) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            if (f.isFile()) {
                size += f.length();
            } else if (f.isDirectory()) {
                size += calculateDirSize(f);
            }
        }
        return size;
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
