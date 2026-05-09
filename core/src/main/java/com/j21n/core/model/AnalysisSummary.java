package com.j21n.core.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record AnalysisSummary(
        int totalFindings,
        Map<Severity, Integer> severityCounts,
        Map<String, Integer> analyzerCounts
) {
    public AnalysisSummary {
        severityCounts = Collections.unmodifiableMap(new EnumMap<>(severityCounts));
        analyzerCounts = Collections.unmodifiableMap(analyzerCounts);
    }
}
