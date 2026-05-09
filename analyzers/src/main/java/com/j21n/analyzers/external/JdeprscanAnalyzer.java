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

public class JdeprscanAnalyzer implements Analyzer {

    @Override
    public String name() {
        return "JdeprscanAnalyzer";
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
                List.of("jdeprscan", "--release", String.valueOf(context.config().getJava().getTargetVersion()), artifact.toString()),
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
                    "jdeprscan",
                    FindingType.ANALYSIS_ERROR,
                    Severity.HIGH,
                    "jdeprscan timed out while analyzing " + artifact.getFileName(),
                    "Verify the build artifact and jdeprscan availability."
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
                    "jdeprscan",
                    FindingType.ANALYSIS_ERROR,
                    Severity.HIGH,
                    "jdeprscan failed: " + result.stderr().trim(),
                    "Verify that jdeprscan is installed and the artifact is valid."
            ));
            return;
        }

        for (String line : result.stdout().lines().toList()) {
            String trimmed = line.trim();
            if (trimmed.isBlank()) {
                continue;
            }
            findings.add(FindingFactory.finding(
                    name(),
                    context.config().getProjectName(),
                    moduleName(context, artifact),
                    relativeFile(context, artifact),
                    null,
                    extractSymbol(trimmed),
                    FindingType.JDK_DEPRECATED_API,
                    Severity.MEDIUM,
                    "Deprecated Java API usage detected: " + trimmed,
                    "Review deprecated API usage and migrate to supported alternatives."
            ));
        }
    }

    private String extractSymbol(String line) {
        int usesIndex = line.indexOf("uses ");
        return usesIndex >= 0 ? line.substring(usesIndex + 5).trim() : line;
    }

    private String relativeFile(AnalyzerContext context, Path artifact) {
        return context.projectRoot().relativize(artifact).toString();
    }

    private String moduleName(AnalyzerContext context, Path artifact) {
        Path relative = context.projectRoot().relativize(artifact);
        return relative.getNameCount() > 1 ? relative.getName(0).toString() : context.config().getProjectName();
    }
}
