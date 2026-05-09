package com.j21n.analyzers.support;

import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;

public final class FindingFactory {

    private FindingFactory() {
    }

    public static Finding finding(
            String analyzerName,
            String projectName,
            String moduleName,
            String file,
            Integer line,
            String symbol,
            FindingType type,
            Severity severity,
            String message,
            String recommendation
    ) {
        String id = analyzerName + ":" + type + ":" + file + ":" + (line == null ? 0 : line);
        return new Finding(id, type, severity, projectName, moduleName, file, line, symbol, message, recommendation, analyzerName);
    }

    public static Finding analysisError(String analyzerName, String projectName, String file, Exception exception) {
        return finding(
                analyzerName,
                projectName,
                null,
                file,
                null,
                null,
                FindingType.ANALYSIS_ERROR,
                Severity.HIGH,
                exception.getMessage(),
                "Fix the target file or adjust analyzer inputs."
        );
    }
}
