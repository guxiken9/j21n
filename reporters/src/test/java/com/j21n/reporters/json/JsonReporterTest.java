package com.j21n.reporters.json;

import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.AnalysisSummary;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonReporterTest {

    @Test
    void writesJsonReport() throws IOException {
        AnalysisResult result = new AnalysisResult(
                new AnalysisSummary(1, Map.of(Severity.HIGH, 1), Map.of("test", 1)),
                java.util.List.of(new Finding("id", FindingType.ANALYSIS_ERROR, Severity.HIGH, "p", null, "f", 1, null, "m", "r", "test"))
        );
        Path output = Files.createTempDirectory("json-report").resolve("report.json");

        new JsonReporter().write(result, output);

        assertTrue(Files.exists(output));
    }
}
