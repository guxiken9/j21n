package com.j21n.reporters.csv;

import com.j21n.core.api.Reporter;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.Finding;
import com.j21n.core.model.ReportFormat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CsvReporter implements Reporter {

    @Override
    public ReportFormat format() {
        return ReportFormat.CSV;
    }

    @Override
    public void write(AnalysisResult result, Path outputFile) throws IOException {
        Files.createDirectories(outputFile.getParent());
        StringBuilder builder = new StringBuilder();
        builder.append("id,type,severity,projectName,moduleName,file,line,symbol,message,recommendation,analyzerName\n");
        for (Finding finding : result.findings()) {
            builder.append(csv(finding.id())).append(',')
                    .append(csv(finding.type().name())).append(',')
                    .append(csv(finding.severity().name())).append(',')
                    .append(csv(finding.projectName())).append(',')
                    .append(csv(finding.moduleName())).append(',')
                    .append(csv(finding.file())).append(',')
                    .append(csv(finding.line() == null ? "" : String.valueOf(finding.line()))).append(',')
                    .append(csv(finding.symbol())).append(',')
                    .append(csv(finding.message())).append(',')
                    .append(csv(finding.recommendation())).append(',')
                    .append(csv(finding.analyzerName())).append('\n');
        }
        Files.writeString(outputFile, builder.toString());
    }

    private String csv(String value) {
        String escaped = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
