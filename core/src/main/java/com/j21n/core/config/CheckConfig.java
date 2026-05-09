package com.j21n.core.config;

import com.j21n.core.model.Severity;

public class CheckConfig {
    private Severity failOnSeverity = Severity.HIGH;

    public Severity getFailOnSeverity() {
        return failOnSeverity;
    }

    public void setFailOnSeverity(Severity failOnSeverity) {
        this.failOnSeverity = failOnSeverity;
    }
}
