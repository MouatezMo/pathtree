package com.mo.pathtree.app.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FilterSettings {

    private List<String> excludePatterns;
    private boolean includeHidden;

    public FilterSettings() {
        excludePatterns = new ArrayList<>();
        // الأنماط الافتراضية
        excludePatterns.add(".git");
        excludePatterns.add("node_modules");
        excludePatterns.add("build");
        includeHidden = false;
    }

    public List<String> getExcludePatterns() {
        return excludePatterns;
    }

    public Set<String> getExcludePatternsAsSet() {
        return new HashSet<>(excludePatterns);
    }

    public void addPattern(String pattern) {
        if (pattern != null && !pattern.trim().isEmpty() && !excludePatterns.contains(pattern.trim())) {
            excludePatterns.add(pattern.trim());
        }
    }

    public void removePattern(String pattern) {
        excludePatterns.remove(pattern);
    }

    public boolean isIncludeHidden() {
        return includeHidden;
    }

    public void setIncludeHidden(boolean include) {
        this.includeHidden = include;
    }
}
