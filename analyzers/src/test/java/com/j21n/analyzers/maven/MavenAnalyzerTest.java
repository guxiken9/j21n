package com.j21n.analyzers.maven;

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

class MavenAnalyzerTest {

    @Test
    void detectsJava8OldPluginAndRiskDependencies() throws IOException {
        Path root = Files.createTempDirectory("maven-analyzer");
        Files.writeString(root.resolve("pom.xml"), """
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>com.example</groupId>
                  <artifactId>sample</artifactId>
                  <version>1.0.0-SNAPSHOT</version>
                  <properties>
                    <maven.compiler.source>1.8</maven.compiler.source>
                    <maven.compiler.target>1.8</maven.compiler.target>
                  </properties>
                  <dependencies>
                    <dependency>
                      <groupId>javax.xml.bind</groupId>
                      <artifactId>jaxb-api</artifactId>
                      <version>2.3.0</version>
                    </dependency>
                    <dependency>
                      <groupId>com.example</groupId>
                      <artifactId>internal-lib</artifactId>
                      <version>1.0.0-SNAPSHOT</version>
                    </dependency>
                  </dependencies>
                  <build>
                    <plugins>
                      <plugin>
                        <artifactId>maven-compiler-plugin</artifactId>
                        <version>3.8.1</version>
                      </plugin>
                    </plugins>
                  </build>
                </project>
                """);

        ToolConfig config = new ToolConfig();
        config.setProjectName("sample");
        List<Finding> findings = new MavenAnalyzer().analyze(new AnalyzerContext(root, config, new ProcessCommandExecutor()));

        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.MAVEN_JAVA_VERSION && finding.severity() == Severity.HIGH));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.MAVEN_PLUGIN_OLD && finding.symbol().equals("maven-compiler-plugin")));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.DEPENDENCY_RISK && finding.symbol().equals("javax.xml.bind:jaxb-api")));
        assertTrue(findings.stream().anyMatch(finding -> finding.type() == FindingType.DEPENDENCY_RISK && finding.severity() == Severity.LOW));
    }
}
