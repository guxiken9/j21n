package com.j21n.core.context;

import com.j21n.core.config.ToolConfig;
import com.j21n.core.exec.CommandExecutor;

import java.nio.file.Path;

public record AnalyzerContext(
        Path projectRoot,
        ToolConfig config,
        CommandExecutor commandExecutor
) {
}
