package com.j21n.core.exec;

public record CommandResult(
        int exitCode,
        String stdout,
        String stderr,
        boolean timedOut
) {
}
