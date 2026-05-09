package com.j21n.analyzers.maven;

import com.j21n.analyzers.support.FindingFactory;
import com.j21n.core.api.Analyzer;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.model.Finding;
import com.j21n.core.model.FindingType;
import com.j21n.core.model.Severity;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MavenAnalyzer implements Analyzer {

    private static final Map<String, String> MIN_PLUGIN_VERSIONS = Map.of(
            "maven-compiler-plugin", "3.11.0",
            "maven-surefire-plugin", "3.2.5",
            "maven-war-plugin", "3.4.0",
            "maven-jar-plugin", "3.4.1"
    );

    private static final Set<String> RISK_DEPENDENCY_PREFIXES = Set.of(
            "javax.xml.bind",
            "javax.xml.ws",
            "javax.activation"
    );

    @Override
    public String name() {
        return "MavenAnalyzer";
    }

    @Override
    public List<Finding> analyze(AnalyzerContext context) {
        List<Finding> findings = new ArrayList<>();
        try {
            List<Path> poms = Files.walk(context.projectRoot())
                    .filter(path -> path.getFileName().toString().equals("pom.xml"))
                    .toList();

            for (Path pom : poms) {
                analyzePom(context, pom, findings);
            }
        } catch (Exception exception) {
            findings.add(FindingFactory.analysisError(name(), context.config().getProjectName(), context.projectRoot().toString(), exception));
        }
        return findings;
    }

    private void analyzePom(AnalyzerContext context, Path pom, List<Finding> findings) throws Exception {
        Document document = newDocumentBuilderFactory().newDocumentBuilder().parse(pom.toFile());
        document.getDocumentElement().normalize();

        String projectName = context.config().getProjectName();
        String moduleName = pom.getParent().equals(context.projectRoot()) ? projectName : context.projectRoot().relativize(pom.getParent()).toString();
        String file = context.projectRoot().relativize(pom).toString();

        checkJavaVersion(document, projectName, moduleName, file, findings);
        checkPlugins(document, projectName, moduleName, file, findings);
        checkDependencies(document, projectName, moduleName, file, findings);
    }

    private void checkJavaVersion(Document document, String projectName, String moduleName, String file, List<Finding> findings) {
        List<String> keys = List.of("maven.compiler.source", "maven.compiler.target", "maven.compiler.release");
        for (String key : keys) {
            String value = firstTagText(document, key);
            if (value != null && value.trim().matches("1\\.8|8")) {
                findings.add(FindingFactory.finding(
                        name(),
                        projectName,
                        moduleName,
                        file,
                        null,
                        key,
                        FindingType.MAVEN_JAVA_VERSION,
                        Severity.HIGH,
                        "Java 8 compiler setting detected: " + key + "=" + value.trim(),
                        "Update compiler settings to target Java 21."
                ));
            }
        }
    }

    private void checkPlugins(Document document, String projectName, String moduleName, String file, List<Finding> findings) {
        NodeList plugins = document.getElementsByTagName("plugin");
        for (int index = 0; index < plugins.getLength(); index++) {
            Element plugin = (Element) plugins.item(index);
            String artifactId = firstChildText(plugin, "artifactId");
            String version = firstChildText(plugin, "version");
            if (artifactId == null || version == null) {
                continue;
            }
            String minVersion = MIN_PLUGIN_VERSIONS.get(artifactId.trim());
            if (minVersion != null && compareVersion(version.trim(), minVersion) < 0) {
                findings.add(FindingFactory.finding(
                        name(),
                        projectName,
                        moduleName,
                        file,
                        null,
                        artifactId.trim(),
                        FindingType.MAVEN_PLUGIN_OLD,
                        Severity.MEDIUM,
                        "Old plugin version detected: " + artifactId.trim() + "=" + version.trim(),
                        "Upgrade to at least " + minVersion + "."
                ));
            }
        }
    }

    private void checkDependencies(Document document, String projectName, String moduleName, String file, List<Finding> findings) {
        NodeList dependencies = document.getElementsByTagName("dependency");
        for (int index = 0; index < dependencies.getLength(); index++) {
            Element dependency = (Element) dependencies.item(index);
            String groupId = firstChildText(dependency, "groupId");
            String artifactId = firstChildText(dependency, "artifactId");
            String version = firstChildText(dependency, "version");
            if (groupId == null || artifactId == null) {
                continue;
            }

            String symbol = groupId.trim() + ":" + artifactId.trim();
            if (RISK_DEPENDENCY_PREFIXES.stream().anyMatch(prefix -> groupId.trim().startsWith(prefix))) {
                findings.add(FindingFactory.finding(
                        name(),
                        projectName,
                        moduleName,
                        file,
                        null,
                        symbol,
                        FindingType.DEPENDENCY_RISK,
                        Severity.MEDIUM,
                        "Migration risk dependency detected: " + symbol,
                        "Review Java 21 compatibility and replacement options."
                ));
            }

            if (version != null && version.contains("SNAPSHOT")) {
                findings.add(FindingFactory.finding(
                        name(),
                        projectName,
                        moduleName,
                        file,
                        null,
                        symbol,
                        FindingType.DEPENDENCY_RISK,
                        Severity.LOW,
                        "SNAPSHOT dependency detected: " + symbol + ":" + version.trim(),
                        "Pin a stable dependency version before migration."
                ));
            }
        }
    }

    private String firstTagText(Document document, String tagName) {
        NodeList nodes = document.getElementsByTagName(tagName);
        return nodes.getLength() == 0 ? null : nodes.item(0).getTextContent();
    }

    private String firstChildText(Element element, String tagName) {
        NodeList nodes = element.getElementsByTagName(tagName);
        return nodes.getLength() == 0 ? null : nodes.item(0).getTextContent();
    }

    private int compareVersion(String left, String right) {
        String[] leftParts = left.split("[.-]");
        String[] rightParts = right.split("[.-]");
        int length = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < length; i++) {
            int leftValue = i < leftParts.length ? parsePart(leftParts[i]) : 0;
            int rightValue = i < rightParts.length ? parsePart(rightParts[i]) : 0;
            if (leftValue != rightValue) {
                return Integer.compare(leftValue, rightValue);
            }
        }
        return 0;
    }

    private int parsePart(String value) {
        try {
            return Integer.parseInt(value.replaceAll("\\D+", ""));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private DocumentBuilderFactory newDocumentBuilderFactory() throws ParserConfigurationException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setNamespaceAware(false);
        return factory;
    }
}
