package com.j21n.reporters.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.j21n.core.api.Reporter;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.ReportFormat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonReporter implements Reporter {

    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public ReportFormat format() {
        return ReportFormat.JSON;
    }

    @Override
    public void write(AnalysisResult result, Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent());
        objectMapper.writeValue(outputFile.toFile(), result);
    }
}
