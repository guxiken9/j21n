package com.j21n.core.api;

import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.ReportFormat;

import java.io.IOException;
import java.nio.file.Path;

public interface Reporter {

    ReportFormat format();

    void write(AnalysisResult result, Path outputFile) throws IOException;
}
