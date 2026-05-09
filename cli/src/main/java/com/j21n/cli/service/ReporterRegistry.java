package com.j21n.cli.service;

import com.j21n.core.api.Reporter;
import com.j21n.core.model.ReportFormat;
import com.j21n.reporters.csv.CsvReporter;
import com.j21n.reporters.json.JsonReporter;
import com.j21n.reporters.markdown.MarkdownReporter;

import java.util.EnumMap;
import java.util.Map;

public class ReporterRegistry {

    private final Map<ReportFormat, Reporter> reporters = new EnumMap<>(ReportFormat.class);

    public ReporterRegistry() {
        reporters.put(ReportFormat.JSON, new JsonReporter());
        reporters.put(ReportFormat.MARKDOWN, new MarkdownReporter());
        reporters.put(ReportFormat.CSV, new CsvReporter());
    }

    public Reporter get(ReportFormat format) {
        return reporters.get(format);
    }
}
