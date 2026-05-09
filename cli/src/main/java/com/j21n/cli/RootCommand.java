package com.j21n.cli;

import com.j21n.cli.command.AnalyzeCommand;
import com.j21n.cli.command.CheckCommand;
import com.j21n.cli.command.InitConfigCommand;
import picocli.CommandLine.Command;

@Command(
        name = "j21-migration",
        mixinStandardHelpOptions = true,
        subcommands = {
                AnalyzeCommand.class,
                CheckCommand.class,
                InitConfigCommand.class
        }
)
public class RootCommand implements Runnable {

    @Override
    public void run() {
    }
}
