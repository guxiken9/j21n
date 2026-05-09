package com.j21n.core.config;

import com.j21n.core.model.ReportFormat;

import java.util.LinkedHashSet;
import java.util.List;

public class ConfigValidator {

    public ToolConfig normalizeAndValidate(ToolConfig config) {
        ToolConfig normalized = config == null ? new ToolConfig() : config;

        if (normalized.getProjectName() == null || normalized.getProjectName().isBlank()) {
            normalized.setProjectName("unknown-project");
        }

        if (normalized.getJava().getTargetVersion() < 9) {
            throw new ConfigException("java.targetVersion must be 9 or higher.");
        }

        String outputDirectory = normalized.getReport().getOutputDirectory();
        if (outputDirectory == null || outputDirectory.isBlank()) {
            throw new ConfigException("report.outputDirectory must not be blank.");
        }

        List<ReportFormat> formats = normalized.getReport().getFormats();
        if (formats == null || formats.isEmpty()) {
            throw new ConfigException("report.formats must contain at least one format.");
        }
        normalized.getReport().setFormats(formats.stream().distinct().collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new)).stream().toList());

        if (normalized.getCheck().getFailOnSeverity() == null) {
            throw new ConfigException("check.failOnSeverity must not be null.");
        }

        return normalized;
    }
}
