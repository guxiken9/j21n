package com.j21n.core.model;

public enum ReportFormat {
    JSON("json"),
    MARKDOWN("md"),
    CSV("csv");

    private final String extension;

    ReportFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }
}
