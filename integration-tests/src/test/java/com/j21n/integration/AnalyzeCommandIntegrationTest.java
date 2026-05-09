package com.j21n.integration;

import com.j21n.cli.RootCommand;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyzeCommandIntegrationTest {

    @Test
    void analyzeGeneratesReportsForSampleProject() throws Exception {
        Path project = Path.of("..", "samples", "app-with-old-pom").toAbsolutePath().normalize();
        Path configFile = Files.createTempFile("j21", ".yml");
        Path outputDir = Files.createTempDirectory("j21-output");

        int exitCode = new CommandLine(new RootCommand()).execute(
                "analyze",
                "--project", project.toString(),
                "--config", configFile.toString(),
                "--output-dir", outputDir.toString()
        );

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputDir.resolve("j21-report.json")));
        assertTrue(Files.exists(outputDir.resolve("j21-report.md")));
    }

    @Test
    void checkFailsWhenHighSeverityFindingExists() throws Exception {
        Path project = Path.of("..", "samples", "app-with-old-pom").toAbsolutePath().normalize();
        Path configFile = Files.createTempFile("j21", ".yml");
        Files.write(configFile, List.of("projectName: sample-app"));

        int exitCode = new CommandLine(new RootCommand()).execute(
                "check",
                "--project", project.toString(),
                "--config", configFile.toString()
        );

        assertEquals(1, exitCode);
    }
}
