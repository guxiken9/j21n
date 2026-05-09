package com.j21n.analyzers.source;

import com.j21n.core.config.ToolConfig;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.exec.ProcessCommandExecutor;
import com.j21n.core.model.Finding;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SourcePatternAnalyzerTest {

    @Test
    void detectsConfiguredPatterns() throws IOException {
        Path root = Files.createTempDirectory("source-pattern");
        Path sourceFile = root.resolve("Sample.java");
        Files.writeString(sourceFile, """
                public class Sample {
                    private final ThreadLocal<String> holder = new ThreadLocal<>();
                }
                """);

        ToolConfig config = new ToolConfig();
        config.setProjectName("sample");
        List<Finding> findings = new SourcePatternAnalyzer().analyze(new AnalyzerContext(root, config, new ProcessCommandExecutor()));

        assertFalse(findings.isEmpty());
    }
}
