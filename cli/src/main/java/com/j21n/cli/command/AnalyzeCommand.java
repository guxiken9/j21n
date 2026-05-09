package com.j21n.cli.command;

import com.j21n.cli.ExitCodes;
import com.j21n.cli.service.AnalysisService;
import com.j21n.cli.service.ReporterRegistry;
import com.j21n.core.config.ConfigException;
import com.j21n.core.config.ConfigLoader;
import com.j21n.core.config.ToolConfig;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.ReportFormat;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "analyze", description = "Analyze a Maven project for Java 21 migration risks.")
public class AnalyzeCommand implements Callable<Integer> {

    @Option(names = "--project", defaultValue = ".", description = "Project root path.")
    Path project;

    @Option(names = "--config", defaultValue = "j21-migration.yml", description = "Config file path.")
    Path configFile;

    @Option(names = "--output-dir", description = "Output directory override.")
    Path outputDir;

    @Option(names = "--format", split = ",", description = "Report formats. Supported: ${COMPLETION-CANDIDATES}")
    List<ReportFormat> formats;

    @Option(names = "--project-name", description = "Project name override.")
    String projectName;

    @Override
    public Integer call() throws Exception {
        Path projectRoot = project.toAbsolutePath().normalize();
        ToolConfig config;
        try {
            config = new ConfigLoader().load(configFile);
        } catch (ConfigException exception) {
            return ExitCodes.CONFIG_ERROR;
        }

        if (projectName != null && !projectName.isBlank()) {
            config.setProjectName(projectName);
        } else if ("unknown-project".equals(config.getProjectName())) {
            config.setProjectName(projectRoot.getFileName().toString());
        }
        if (outputDir != null) {
            config.getReport().setOutputDirectory(outputDir.toString());
        }
        if (formats != null && !formats.isEmpty()) {
            config.getReport().setFormats(formats);
        }

        AnalysisResult result = new AnalysisService().analyze(projectRoot, config);
        ReporterRegistry registry = new ReporterRegistry();
        Path reportDir = projectRoot.resolve(config.getReport().getOutputDirectory()).normalize();
        for (ReportFormat format : config.getReport().getFormats()) {
            registry.get(format).write(result, reportDir.resolve("j21-report." + format.extension()));
        }
        return result.findings().stream().anyMatch(finding -> finding.type().name().equals("ANALYSIS_ERROR"))
                ? ExitCodes.ANALYSIS_ERROR
                : ExitCodes.SUCCESS;
    }
}
