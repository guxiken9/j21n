package com.j21n.reporters.csv;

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

class CsvReporterTest {

    @Test
    void writesCsvReport() throws IOException {
        AnalysisResult result = new AnalysisResult(
                new AnalysisSummary(1, Map.of(Severity.HIGH, 1), Map.of("test", 1)),
                List.of(new Finding("id", FindingType.ANALYSIS_ERROR, Severity.HIGH, "p", "m", "f", 1, "symbol", "m", "r", "test"))
        );
        Path output = Files.createTempDirectory("csv-report").resolve("report.csv");

        new CsvReporter().write(result, output);

        String content = Files.readString(output);
        assertTrue(content.contains("\"id\""));
        assertTrue(content.contains("\"ANALYSIS_ERROR\""));
    }
}
