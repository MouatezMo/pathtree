package com.mo.pathtree.app.model;

import com.mo.pathtree.app.core.PathScanner;

public class TreeLineData {

    private String displayText;
    private String prefix;
    private String connector;
    private String icon;
    private String name;
    private PathScanner.PathNode node;
    private boolean isRoot;

    public TreeLineData(String displayText, String prefix, String connector,
                        String icon, String name, PathScanner.PathNode node, boolean isRoot) {
        this.displayText = displayText;
        this.prefix = prefix;
        this.connector = connector;
        this.icon = icon;
        this.name = name;
        this.node = node;
        this.isRoot = isRoot;
    }

    public String getDisplayText() { return displayText; }
    public String getPrefix() { return prefix; }
    public String getConnector() { return connector; }
    public String getIcon() { return icon; }
    public String getName() { return name; }
    public PathScanner.PathNode getNode() { return node; }
    public boolean isRoot() { return isRoot; }
}
