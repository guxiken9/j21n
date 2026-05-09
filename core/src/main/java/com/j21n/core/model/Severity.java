package com.j21n.core.model;

public enum Severity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    INFO;

    public boolean isAtLeast(Severity other) {
        return this.ordinal() <= other.ordinal();
    }
}
