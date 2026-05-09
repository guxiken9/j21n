package com.j21n.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Finding(
        String id,
        FindingType type,
        Severity severity,
        String projectName,
        String moduleName,
        String file,
        Integer line,
        String symbol,
        String message,
        String recommendation,
        String analyzerName
) {
}
