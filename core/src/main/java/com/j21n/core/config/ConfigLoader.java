package com.j21n.core.config;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigLoader {

    public ToolConfig load(Path path) throws IOException {
        if (Files.notExists(path)) {
            return new ToolConfig();
        }

        LoaderOptions options = new LoaderOptions();
        Yaml yaml = new Yaml(new Constructor(ToolConfig.class, options));
        try (InputStream inputStream = Files.newInputStream(path)) {
            ToolConfig config = yaml.load(inputStream);
            return config == null ? new ToolConfig() : config;
        }
    }
}
