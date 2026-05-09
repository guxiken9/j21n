package com.j21n.core.config;

import com.j21n.core.model.ReportFormat;

import java.util.ArrayList;
import java.util.List;

public class ReportConfig {
    private List<ReportFormat> formats = new ArrayList<>(List.of(ReportFormat.JSON, ReportFormat.MARKDOWN, ReportFormat.CSV));
    private String outputDirectory = "build/j21-report";

    public List<ReportFormat> getFormats() {
        return formats;
    }

    public void setFormats(List<ReportFormat> formats) {
        this.formats = formats == null ? new ArrayList<>() : new ArrayList<>(formats);
    }

    public String getOutputDirectory() {
        return outputDirectory;
    }

    public void setOutputDirectory(String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }
}
