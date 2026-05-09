package com.j21n.core.service;

import com.j21n.core.model.AnalysisSummary;
import com.j21n.core.model.Finding;
import com.j21n.core.model.Severity;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalysisSummaryFactory {

    public AnalysisSummary create(List<Finding> findings) {
        Map<Severity, Integer> severityCounts = new EnumMap<>(Severity.class);
        for (Severity severity : Severity.values()) {
            severityCounts.put(severity, 0);
        }

        Map<String, Integer> analyzerCounts = new HashMap<>();
        for (Finding finding : findings) {
            severityCounts.computeIfPresent(finding.severity(), (key, count) -> count + 1);
            analyzerCounts.merge(finding.analyzerName(), 1, Integer::sum);
        }

        return new AnalysisSummary(findings.size(), severityCounts, analyzerCounts);
    }
}
