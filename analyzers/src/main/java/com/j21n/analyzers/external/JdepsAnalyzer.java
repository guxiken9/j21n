package com.j21n.analyzers.external;

import com.j21n.analyzers.support.FindingFactory;
import com.j21n.core.api.Analyzer;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.exec.CommandResult;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class JdepsAnalyzer implements Analyzer {

    @Override
    public String name() {
        return "JdepsAnalyzer";
    }

    @Override
    public List<Finding> analyze(AnalyzerContext context) {
        List<Finding> findings = new ArrayList<>();
        try {
            for (Path artifact : ArtifactLocator.findArtifacts(context.projectRoot())) {
                analyzeArtifact(context, artifact, findings);
            }
        } catch (Exception exception) {
            findings.add(FindingFactory.analysisError(name(), context.config().getProjectName(), context.projectRoot().toString(), exception));
        }
        return findings;
    }

    private void analyzeArtifact(AnalyzerContext context, Path artifact, List<Finding> findings) throws Exception {
        CommandResult result = context.commandExecutor().execute(
                List.of("jdeps", "--jdk-internals", artifact.toString()),
                context.projectRoot(),
                Duration.ofSeconds(30)
        );

        if (result.timedOut()) {
            findings.add(FindingFactory.finding(
                    name(),
                    context.config().getProjectName(),
                    moduleName(context, artifact),
                    relativeFile(context, artifact),
                    null,
                    "jdeps",
                    FindingType.ANALYSIS_ERROR,
                    Severity.HIGH,
                    "jdeps timed out while analyzing " + artifact.getFileName(),
                    "Verify the build artifact and jdeps availability."
            ));
            return;
        }

        if (result.exitCode() != 0 && result.stdout().isBlank()) {
            findings.add(FindingFactory.finding(
                    name(),
                    context.config().getProjectName(),
                    moduleName(context, artifact),
                    relativeFile(context, artifact),
                    null,
                    "jdeps",
                    FindingType.ANALYSIS_ERROR,
                    Severity.HIGH,
                    "jdeps failed: " + result.stderr().trim(),
                    "Verify that jdeps is installed and the artifact is valid."
            ));
            return;
        }

        for (String line : result.stdout().lines().toList()) {
            String trimmed = line.trim();
            if (!trimmed.contains("->")) {
                continue;
            }
            findings.add(FindingFactory.finding(
                    name(),
                    context.config().getProjectName(),
                    moduleName(context, artifact),
                    relativeFile(context, artifact),
                    null,
                    extractRightSide(trimmed),
                    FindingType.JDK_INTERNAL_API,
                    Severity.HIGH,
                    "JDK internal API usage detected: " + trimmed,
                    "Replace internal JDK API usage with supported Java SE APIs."
            ));
        }
    }

    private String extractRightSide(String line) {
        String[] parts = line.split("->", 2);
        return parts.length < 2 ? line : parts[1].trim();
    }

    private String relativeFile(AnalyzerContext context, Path artifact) {
        return context.projectRoot().relativize(artifact).toString();
    }

    private String moduleName(AnalyzerContext context, Path artifact) {
        Path relative = context.projectRoot().relativize(artifact);
        return relative.getNameCount() > 1 ? relative.getName(0).toString() : context.config().getProjectName();
    }
}
