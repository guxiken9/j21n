package com.j21n.reporters.markdown;

import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.AnalysisSummary;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownReporterTest {

    @Test
    void writesSummaryAnalyzerCountsAndFindings() throws IOException {
        AnalysisResult result = new AnalysisResult(
                new AnalysisSummary(2, Map.of(Severity.HIGH, 1, Severity.LOW, 1), Map.of("MavenAnalyzer", 1, "SourcePatternAnalyzer", 1)),
                List.of(
                        new Finding("1", FindingType.SOURCE_PATTERN_RISK, Severity.LOW, "p", "m1", "A.java", 10, "ThreadLocal", "low", "check", "SourcePatternAnalyzer"),
                        new Finding("2", FindingType.MAVEN_JAVA_VERSION, Severity.HIGH, "p", "m1", "pom.xml", null, "maven.compiler.source", "high", "fix", "MavenAnalyzer")
                )
        );
        Path output = Files.createTempDirectory("markdown-report").resolve("report.md");

        new MarkdownReporter().write(result, output);

        String content = Files.readString(output);
        assertTrue(content.contains("## Analyzer Counts"));
        assertTrue(content.contains("- MavenAnalyzer: 1"));
        assertTrue(content.contains("- SourcePatternAnalyzer: 1"));
        assertTrue(content.indexOf("MAVEN_JAVA_VERSION / HIGH") < content.indexOf("SOURCE_PATTERN_RISK / LOW"));
    }
}
