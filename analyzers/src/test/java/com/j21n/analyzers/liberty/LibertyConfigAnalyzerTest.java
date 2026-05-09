package com.j21n.analyzers.liberty;

import com.j21n.core.config.ToolConfig;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.exec.ProcessCommandExecutor;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LibertyConfigAnalyzerTest {

    @Test
    void detectsJvmOptionAndServerXmlRisks() throws IOException {
        Path root = Files.createTempDirectory("liberty-analyzer");
        Files.writeString(root.resolve("server.xml"), """
                <server>
                    <featureManager>
                        <feature>servlet-2.5</feature>
                    </featureManager>
                    <classloader delegation="parentLast" />
                </server>
                """);
        Files.writeString(root.resolve("jvm.options"), """
                -XX:MaxPermSize=256m
                --illegal-access=permit
                """);

        ToolConfig config = new ToolConfig();
        config.setProjectName("sample");
        List<Finding> findings = new LibertyConfigAnalyzer().analyze(new AnalyzerContext(root, config, new ProcessCommandExecutor()));

        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.LIBERTY_JVM_OPTION_RISK && finding.symbol().equals("MaxPermSize")));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.LIBERTY_JVM_OPTION_RISK && finding.symbol().equals("illegal-access") && finding.severity() == Severity.HIGH));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.LIBERTY_CONFIG_RISK && finding.symbol().equals("parentLast")));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.LIBERTY_CONFIG_RISK && finding.symbol().equals("servlet-2.5")));
    }
}
