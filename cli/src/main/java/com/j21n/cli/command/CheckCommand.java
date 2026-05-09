package com.j21n.cli.command;

import com.j21n.cli.service.AnalysisService;
import com.j21n.core.config.ConfigLoader;
import com.j21n.core.config.ToolConfig;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.Finding;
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

    @Override
    public Integer call() throws Exception {
        ToolConfig config = new ConfigLoader().load(configFile);
        AnalysisResult result = new AnalysisService().analyze(project.toAbsolutePath().normalize(), config);
        boolean analysisError = result.findings().stream().anyMatch(finding -> finding.type().name().equals("ANALYSIS_ERROR"));
        if (analysisError) {
            return 2;
        }
        return result.findings().stream().map(Finding::severity).anyMatch(severity -> severity.isAtLeast(config.getCheck().getFailOnSeverity())) ? 1 : 0;
    }
}
