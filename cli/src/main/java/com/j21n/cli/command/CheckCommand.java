package com.j21n.cli.command;

import com.j21n.cli.ExitCodes;
import com.j21n.cli.service.AnalysisService;
import com.j21n.core.config.ConfigException;
import com.j21n.core.config.ConfigLoader;
import com.j21n.core.config.ToolConfig;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.Finding;
import com.j21n.core.model.Severity;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "check", description = "Evaluate findings against CI threshold.")
public class CheckCommand implements Callable<Integer> {

    @Option(names = "--project", defaultValue = ".", description = "Project root path.")
    Path project;

    @Option(names = "--config", defaultValue = "j21-migration.yml", description = "Config file path.")
    Path configFile;

    @Option(names = "--fail-on-severity", description = "Severity threshold override.")
    Severity failOnSeverity;

    @Override
    public Integer call() throws Exception {
        Path projectRoot = project.toAbsolutePath().normalize();
        ToolConfig config;
        try {
            config = new ConfigLoader().load(configFile);
        } catch (ConfigException exception) {
            return ExitCodes.CONFIG_ERROR;
        }
        if (failOnSeverity != null) {
            config.getCheck().setFailOnSeverity(failOnSeverity);
        }

        AnalysisResult result = new AnalysisService().analyze(projectRoot, config);
        boolean analysisError = result.findings().stream().anyMatch(finding -> finding.type().name().equals("ANALYSIS_ERROR"));
        if (analysisError) {
            return ExitCodes.ANALYSIS_ERROR;
        }
        return result.findings().stream().map(Finding::severity).anyMatch(severity -> severity.isAtLeast(config.getCheck().getFailOnSeverity()))
                ? ExitCodes.THRESHOLD_EXCEEDED
                : ExitCodes.SUCCESS;
    }
}
