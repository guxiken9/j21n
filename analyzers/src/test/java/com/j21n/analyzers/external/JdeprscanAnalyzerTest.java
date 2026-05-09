package com.j21n.analyzers.external;

import com.j21n.core.config.ToolConfig;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.exec.CommandExecutor;
import com.j21n.core.exec.CommandResult;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JdeprscanAnalyzerTest {

    @Test
    void parsesJdeprscanOutputIntoFindings() throws IOException {
        Path root = Files.createTempDirectory("jdeprscan-analyzer");
        Path classesDir = root.resolve(Path.of("module-a", "target", "classes"));
        Files.createDirectories(classesDir);
        CommandExecutor executor = new StubCommandExecutor(new CommandResult(
                0,
                "class com.example.LegacyUse uses deprecated method java.lang.Thread::stop() \n",
                "",
                false
        ));

        ToolConfig config = new ToolConfig();
        config.setProjectName("sample");
        List<Finding> findings = new JdeprscanAnalyzer().analyze(new AnalyzerContext(root, config, executor));

        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.JDK_DEPRECATED_API));
        assertTrue(findings.stream().anyMatch(finding -> finding.severity() == Severity.MEDIUM));
    }

    @Test
    void reportsAnalysisErrorWhenJdeprscanFails() throws IOException {
        Path root = Files.createTempDirectory("jdeprscan-failure");
        Path classesDir = root.resolve(Path.of("module-a", "target", "classes"));
        Files.createDirectories(classesDir);
        CommandExecutor executor = new StubCommandExecutor(new CommandResult(
                1,
                "",
                "jdeprscan: command not found",
                false
        ));

        ToolConfig config = new ToolConfig();
        config.setProjectName("sample");
        List<Finding> findings = new JdeprscanAnalyzer().analyze(new AnalyzerContext(root, config, executor));

        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.ANALYSIS_ERROR));
    }

    private record StubCommandExecutor(CommandResult result) implements CommandExecutor {
        @Override
        public CommandResult execute(List<String> command, Path workingDirectory, Duration timeout) {
            return result;
        }
    }
}
