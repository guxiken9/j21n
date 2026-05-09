package com.j21n.cli;

import picocli.CommandLine;

public final class J21MigrationApplication {

    private J21MigrationApplication() {
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new RootCommand()).execute(args);
        System.exit(exitCode);
    }
}
