package com.j21n.core.exec;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public interface CommandExecutor {

    CommandResult execute(List<String> command, Path workingDirectory, Duration timeout) throws IOException, InterruptedException;
}
