package com.j21n.cli.command;

import com.j21n.cli.ExitCodes;
import com.j21n.core.config.ConfigWriter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "init-config", description = "Generate a default config file.")
public class InitConfigCommand implements Callable<Integer> {

    @Option(names = "--output", defaultValue = "j21-migration.yml", description = "Config output path.")
    Path output;

    @Option(names = "--force", description = "Overwrite existing config.")
    boolean force;

    @Override
    public Integer call() throws Exception {
        if (Files.exists(output) && !force) {
            return ExitCodes.CONFIG_ERROR;
        }
        if (output.getParent() != null) {
            Files.createDirectories(output.getParent());
        }
        Files.writeString(output, ConfigWriter.defaultConfigYaml());
        return ExitCodes.SUCCESS;
    }
}
