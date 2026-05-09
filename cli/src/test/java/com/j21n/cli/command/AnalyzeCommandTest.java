package com.j21n.cli.command;

import com.j21n.cli.ExitCodes;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyzeCommandTest {

    @Test
    void returnsConfigErrorForInvalidConfig() throws Exception {
        Path configFile = Files.createTempFile("j21-invalid", ".yml");
        Files.writeString(configFile, """
                report:
                  formats: []
                """);

        AnalyzeCommand command = new AnalyzeCommand();
        command.project = Files.createTempDirectory("j21-project");
        command.configFile = configFile;

        assertEquals(ExitCodes.CONFIG_ERROR, command.call());
    }
}
