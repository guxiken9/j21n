package com.j21n.integration;

import com.j21n.cli.RootCommand;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvAnalyzeCommandIntegrationTest {

    @Test
    void analyzeGeneratesCsvWhenRequested() throws Exception {
        Path project = Path.of("..", "samples", "app-with-old-pom").toAbsolutePath().normalize();
        Path configFile = Files.createTempFile("j21", ".yml");
        Path outputDir = Files.createTempDirectory("j21-output-csv");

        int exitCode = new CommandLine(new RootCommand()).execute(
                "analyze",
                "--project", project.toString(),
                "--config", configFile.toString(),
                "--output-dir", outputDir.toString(),
                "--format", "CSV"
        );

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputDir.resolve("j21-report.csv")));
    }
}
