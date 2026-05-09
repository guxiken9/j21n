package com.j21n.cli.command;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InitConfigCommandTest {

    @Test
    void writesConfigFile() throws Exception {
        Path output = Files.createTempDirectory("j21-config").resolve("j21-migration.yml");
        InitConfigCommand command = new InitConfigCommand();
        command.output = output;
        command.force = true;

        int exitCode = command.call();

        assertEquals(0, exitCode);
        assertTrue(Files.exists(output));
        assertTrue(Files.readString(output).contains("- CSV"));
    }
}
