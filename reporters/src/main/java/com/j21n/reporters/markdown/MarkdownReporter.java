package com.j21n.reporters.markdown;

import com.j21n.core.api.Reporter;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.Finding;
import com.j21n.core.model.ReportFormat;
import com.j21n.core.model.Severity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;

public class MarkdownReporter implements Reporter {

    @Override
    public ReportFormat format() {
        return ReportFormat.MARKDOWN;
    }

    @Override
    public void write(AnalysisResult result, Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent());
        Files.writeString(outputFile, toMarkdown(result));
    }

    private String toMarkdown(AnalysisResult result) {
        StringBuilder builder = new StringBuilder();
        builder.append("# Java21 Migration Report\n\n");
        builder.append("## Summary\n\n");
        builder.append("- Total Findings: ").append(result.summary().totalFindings()).append('\n');
        for (Severity severity : Severity.values()) {
            builder.append("- ").append(severity.name()).append(": ")
                    .append(result.summary().severityCounts().getOrDefault(severity, 0))
                    .append('\n');
        }
        if (!result.summary().analyzerCounts().isEmpty()) {
            builder.append("\n## Analyzer Counts\n\n");
            result.summary().analyzerCounts().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> builder.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append('\n'));
        }

        builder.append("\n## Findings\n\n");
        if (result.findings().isEmpty()) {
            builder.append("No findings.\n");
            return builder.toString();
        }

        for (Finding finding : result.findings().stream()
                .sorted(Comparator.comparing(Finding::severity).thenComparing(Finding::analyzerName).thenComparing(Finding::file))
                .toList()) {
            builder.append("### ").append(finding.type()).append(" / ").append(finding.severity()).append('\n');
            builder.append("- Analyzer: ").append(finding.analyzerName()).append('\n');
            builder.append("- File: ").append(finding.file()).append('\n');
            if (finding.line() != null) {
                builder.append("- Line: ").append(finding.line()).append('\n');
            }
            builder.append("- Message: ").append(finding.message()).append('\n');
            builder.append("- Recommendation: ").append(finding.recommendation()).append("\n\n");
        }
        return builder.toString();
    }
}
