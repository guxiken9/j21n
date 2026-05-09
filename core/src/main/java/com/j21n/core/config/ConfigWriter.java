package com.j21n.core.config;

public final class ConfigWriter {

    private ConfigWriter() {
    }

    public static String defaultConfigYaml() {
        return """
                projectName: sample-app
                                
                java:
                  targetVersion: 21
                                
                report:
                  outputDirectory: build/j21-report
                  formats:
                    - JSON
                    - MARKDOWN
                    - CSV
                                
                check:
                  failOnSeverity: HIGH
                """;
    }
}
