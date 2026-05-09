package com.j21n.core.config;

public class ToolConfig {
    private String projectName = "unknown-project";
    private JavaConfig java = new JavaConfig();
    private ReportConfig report = new ReportConfig();
    private CheckConfig check = new CheckConfig();

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public JavaConfig getJava() {
        return java;
    }

    public void setJava(JavaConfig java) {
        this.java = java == null ? new JavaConfig() : java;
    }

    public ReportConfig getReport() {
        return report;
    }

    public void setReport(ReportConfig report) {
        this.report = report == null ? new ReportConfig() : report;
    }

    public CheckConfig getCheck() {
        return check;
    }

    public void setCheck(CheckConfig check) {
        this.check = check == null ? new CheckConfig() : check;
    }
}
