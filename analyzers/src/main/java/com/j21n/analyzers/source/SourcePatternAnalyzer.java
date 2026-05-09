package com.j21n.analyzers.source;

import com.j21n.analyzers.support.FindingFactory;
import com.j21n.core.api.Analyzer;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SourcePatternAnalyzer implements Analyzer {

    private static final Map<String, Severity> PATTERNS = new LinkedHashMap<>();

    static {
        PATTERNS.put("sun.misc.", Severity.HIGH);
        PATTERNS.put("com.sun.", Severity.HIGH);
        PATTERNS.put("javax.xml.bind", Severity.HIGH);
        PATTERNS.put("javax.xml.ws", Severity.HIGH);
        PATTERNS.put("setAccessible(true)", Severity.HIGH);
        PATTERNS.put("ObjectInputStream", Severity.MEDIUM);
        PATTERNS.put("ThreadLocal", Severity.LOW);
        PATTERNS.put("SimpleDateFormat", Severity.LOW);
    }

    @Override
    public String name() {
        return "SourcePatternAnalyzer";
    }

    @Override
    public List<Finding> analyze(AnalyzerContext context) {
        List<Finding> findings = new ArrayList<>();
        try {
            List<Path> sourceFiles = Files.walk(context.projectRoot())
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();

            for (Path sourceFile : sourceFiles) {
                analyzeFile(context, sourceFile, findings);
            }
        } catch (Exception exception) {
            findings.add(FindingFactory.analysisError(name(), context.config().getProjectName(), context.projectRoot().toString(), exception));
        }
        return findings;
    }

    private void analyzeFile(AnalyzerContext context, Path sourceFile, List<Finding> findings) throws IOException {
        List<String> lines = Files.readAllLines(sourceFile);
        String file = context.projectRoot().relativize(sourceFile).toString();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            for (Map.Entry<String, Severity> entry : PATTERNS.entrySet()) {
                if (line.contains(entry.getKey())) {
                    findings.add(FindingFactory.finding(
                            name(),
                            context.config().getProjectName(),
                            moduleName(context, sourceFile),
                            file,
                            i + 1,
                            entry.getKey(),
                            FindingType.SOURCE_PATTERN_RISK,
                            entry.getValue(),
                            "Source pattern detected: " + entry.getKey(),
                            "Review this usage for Java 21 migration compatibility."
                    ));
                }
            }
        }
    }

    private String moduleName(AnalyzerContext context, Path sourceFile) {
        Path relative = context.projectRoot().relativize(sourceFile);
        return relative.getNameCount() > 1 ? relative.getName(0).toString() : context.config().getProjectName();
    }
}
