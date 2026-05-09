package com.j21n.core.model;

import java.util.List;

public record AnalysisResult(
        AnalysisSummary summary,
        List<Finding> findings
) {
    public AnalysisResult {
        findings = List.copyOf(findings);
    }
}
