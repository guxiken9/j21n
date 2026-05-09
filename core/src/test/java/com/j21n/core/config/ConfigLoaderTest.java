package com.j21n.core.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigLoaderTest {

    @Test
    void loadsYamlConfig() throws IOException {
        Path tempFile = Files.createTempFile("j21", ".yml");
        Files.writeString(tempFile, """
                projectName: test-project
                check:
                  failOnSeverity: MEDIUM
                """);

        ToolConfig config = new ConfigLoader().load(tempFile);

        assertEquals("test-project", config.getProjectName());
        assertEquals("build/j21-report", config.getReport().getOutputDirectory());
        assertEquals("MEDIUM", config.getCheck().getFailOnSeverity().name());
    }

    @Test
    void rejectsInvalidConfig() throws IOException {
        Path tempFile = Files.createTempFile("j21-invalid", ".yml");
        Files.writeString(tempFile, """
                java:
                  targetVersion: 8
                report:
                  formats: []
                """);

        assertThrows(ConfigException.class, () -> new ConfigLoader().load(tempFile));
    }
}
