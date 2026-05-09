package com.j21n.analyzers.liberty;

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

public class LibertyConfigAnalyzer implements Analyzer {

    private static final Map<String, Severity> JVM_OPTION_PATTERNS = new LinkedHashMap<>();
    private static final List<String> XML_PATTERNS = List.of("parentLast", "servlet-2.5", "javaee-7.0");

    static {
        JVM_OPTION_PATTERNS.put("MaxPermSize", Severity.HIGH);
        JVM_OPTION_PATTERNS.put("PermSize", Severity.HIGH);
        JVM_OPTION_PATTERNS.put("UseConcMarkSweepGC", Severity.HIGH);
        JVM_OPTION_PATTERNS.put("illegal-access", Severity.HIGH);
    }

    @Override
    public String name() {
        return "LibertyConfigAnalyzer";
    }

    @Override
    public List<Finding> analyze(AnalyzerContext context) {
        List<Finding> findings = new ArrayList<>();
        try {
            List<Path> files = Files.walk(context.projectRoot())
                    .filter(Files::isRegularFile)
                    .filter(this::isTargetFile)
                    .toList();
            for (Path file : files) {
                analyzeFile(context, file, findings);
            }
        } catch (Exception exception) {
            findings.add(FindingFactory.analysisError(name(), context.config().getProjectName(), context.projectRoot().toString(), exception));
        }
        return findings;
    }

    private boolean isTargetFile(Path path) {
        String name = path.getFileName().toString();
        return name.equals("server.xml")
                || name.equals("jvm.options")
                || name.equals("bootstrap.properties")
                || name.equals("server.env");
    }

    private void analyzeFile(AnalyzerContext context, Path filePath, List<Finding> findings) throws IOException {
        List<String> lines = Files.readAllLines(filePath);
        String file = context.projectRoot().relativize(filePath).toString();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            for (Map.Entry<String, Severity> entry : JVM_OPTION_PATTERNS.entrySet()) {
                if (line.contains(entry.getKey())) {
                    findings.add(FindingFactory.finding(
                            name(),
                            context.config().getProjectName(),
                            moduleName(context, filePath),
                            file,
                            i + 1,
                            entry.getKey(),
                            FindingType.LIBERTY_JVM_OPTION_RISK,
                            entry.getValue(),
                            "Liberty JVM option risk detected: " + entry.getKey(),
                            "Remove or replace this JVM option for Java 21 compatibility."
                    ));
                }
            }
            if (filePath.getFileName().toString().equals("server.xml")) {
                for (String pattern : XML_PATTERNS) {
                    if (line.contains(pattern)) {
                        findings.add(FindingFactory.finding(
                                name(),
                                context.config().getProjectName(),
                                moduleName(context, filePath),
                                file,
                                i + 1,
                                pattern,
                                FindingType.LIBERTY_CONFIG_RISK,
                                Severity.MEDIUM,
                                "Liberty configuration risk detected: " + pattern,
                                "Review Liberty feature or classloader settings for Java 21."
                        ));
                    }
                }
            }
        }
    }

    private String moduleName(AnalyzerContext context, Path file) {
        Path relative = context.projectRoot().relativize(file);
        return relative.getNameCount() > 1 ? relative.getName(0).toString() : context.config().getProjectName();
    }
}
