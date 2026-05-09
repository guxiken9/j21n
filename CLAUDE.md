# CLAUDE.md

# Project Overview

This project is a Java8 → Java21 migration support CLI tool.

Purpose:

- Analyze Maven projects
- Detect Java21 migration risks
- Generate reports
- Support CI integration
- Reduce migration risks

Initial version focuses on:

- Analysis
- Detection
- Reporting

The initial version MUST NOT perform large-scale automatic source rewriting.

---

# Tech Stack

- Java 21
- Maven multi-module
- picocli
- Jackson
- SnakeYAML
- SLF4J + Logback
- JUnit 5

---

# Project Structure

```text
j21-migration-tool/
├── cli/
├── core/
├── analyzers/
├── reporters/
├── integration-tests/
├── samples/
└── docs/
```

---

# Design Principles

# 1. Safety First

This tool is intended for enterprise migration projects.

Avoid dangerous automatic transformations.

The tool should prioritize:

- detection
- visibility
- reporting

over aggressive rewriting.

---

# 2. Analyzer Isolation

Each Analyzer should be:

- independently testable
- independently executable
- stateless if possible

Avoid strong coupling between analyzers.

---

# 3. Reporting Consistency

All findings must be normalized into the same model.

Use Finding as the unified output model.

---

# 4. Enterprise-Friendly

Assume:

- large codebases
- many Maven modules
- legacy Java8 code
- Liberty-based applications
- corporate CI environments

Avoid assumptions that only work for modern greenfield projects.

---

# Coding Rules

# General

- Prefer simple and readable code.
- Avoid unnecessary abstraction.
- Avoid reflection unless required.
- Avoid framework-heavy implementations.
- Prefer composition over inheritance.

---

# Development Workflow

When implementing this project, follow this cycle by default:

1. implement
2. run tests
3. if tests pass, create a git commit immediately

Do not wait for an extra user confirmation before committing after a successful test run unless the user explicitly asks to review first or to avoid commits.

---

# Logging

Use SLF4J.

Do not use System.out.println.

---

# Error Handling

Analysis failures should NOT crash the entire process.

Convert failures into Finding entries when possible.

Use:

```java
FindingType.ANALYSIS_ERROR
```

---

# External Commands

Use a dedicated abstraction for external command execution.

Required features:

- timeout
- stdout capture
- stderr capture
- exit code handling

Support:

- Windows
- Linux

---

# Analyzer Guidelines

# MavenAnalyzer

Responsibilities:

- parse pom.xml
- detect old plugin versions
- detect Java8 configuration
- detect migration-risk dependencies

Avoid full Maven lifecycle execution in initial implementation.

---

# SourcePatternAnalyzer

Initial implementation:

- regex-based scanning

Future versions may use AST parsing.

Avoid building a custom Java parser in Phase1.

---

# LibertyConfigAnalyzer

Target files:

- server.xml
- jvm.options
- bootstrap.properties
- server.env

Detect:

- outdated JVM options
- Java8-specific settings

---

# JdepsAnalyzer

Use external jdeps command.

Example:

```bash
jdeps --jdk-internals
```

Parse stdout into Finding objects.

---

# JdeprscanAnalyzer

Use external jdeprscan command.

Handle classpath resolution carefully.

---

# Reporting Rules

# MarkdownReporter

Output should be human-readable.

Include:

- summary
- severity counts
- grouped findings
- recommendations

---

# JsonReporter

JSON should be stable and machine-readable.

This output may later be consumed by CI systems.

---

# Testing Strategy

# Unit Tests

Each Analyzer must have unit tests.

Use sample source files.

---

# Integration Tests

Use sample Maven projects under:

```text
samples/
```

Integration tests should verify:

- CLI execution
- report generation
- exit codes

---

# Future Extensions

Planned future features:

- OpenRewrite integration
- SARIF export
- GitHub Actions support
- Jenkins integration
- HTML reports
- automatic migration PR generation

Design current implementation with future extensibility in mind.

---

# Explicit Non-Goals

The following are OUT OF SCOPE for initial implementation:

- Jakarta migration
- Spring Boot migration
- automatic DTO record conversion
- virtual thread migration
- business logic rewriting
- full AST semantic analysis

---

# Recommended Implementation Order

1. core
2. reporters
3. SourcePatternAnalyzer
4. MavenAnalyzer
5. LibertyConfigAnalyzer
6. ExternalCommandExecutor
7. JdepsAnalyzer
8. JdeprscanAnalyzer
9. CLI
10. integration-tests

---

# Important

The tool should help enterprise teams safely migrate to Java21.

Safety and observability are more important than aggressive modernization.
