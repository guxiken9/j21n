# Java8 → Java21 移行支援ツール 設計書

# 1. 概要

本ツールは、Java8からJava21への移行に伴うリスクを検出し、
解析結果をレポート出力するCLIツールである。

目的は以下。

- Java21移行時のリスクを可視化する
- アプリ毎の移行難易度を把握する
- 人手確認の漏れを減らす
- CIへ統合可能にする
- 将来的な自動変換の基盤とする

本ツールは初期版では「解析・検出・レポート生成」に特化する。

ソースコードの大規模自動変換は行わない。

---

# 2. 対象

## 2.1 対象プロジェクト

- Mavenプロジェクト
- Java8アプリケーション
- Java8/Java21系社内ライブラリ
- Java8/Java21系社内フレームワーク
- WAR/JARプロジェクト
- Liberty上で稼働するWebアプリ

## 2.2 初期版対象外

- Spring Boot移行
- Jakarta EE移行
- 自動リファクタリング
- DTOのrecord化
- Stream全面変換
- virtual threads導入
- 業務ロジック解析

---

# 3. アーキテクチャ

```text
j21-migration-tool
├── cli
├── core
├── analyzers
├── reporters
└── integration-tests
```

---

# 4. Mavenモジュール

## 4.1 cli

CLIエントリポイント。

利用ライブラリ:

- picocli

責務:

- コマンド解析
- 設定読込
- Analyzer実行制御
- Reporter呼び出し
- 終了コード制御

---

## 4.2 core

共通モデル・設定管理。

責務:

- Finding
- Severity
- Analyzer API
- Config
- 実行コンテキスト
- 共通ユーティリティ

---

## 4.3 analyzers

各種解析機能。

実装対象:

- MavenAnalyzer
- SourcePatternAnalyzer
- LibertyConfigAnalyzer
- JdepsAnalyzer
- JdeprscanAnalyzer

---

## 4.4 reporters

レポート出力。

出力形式:

- JSON
- Markdown
- CSV

---

## 4.5 integration-tests

統合テスト。

サンプルプロジェクトを用意する。

---

# 5. Findingモデル

```java
public class Finding {
    private String id;
    private FindingType type;
    private Severity severity;
    private String projectName;
    private String moduleName;
    private String file;
    private Integer line;
    private String symbol;
    private String message;
    private String recommendation;
    private String analyzerName;
}
```

---

# 6. Severity

```java
public enum Severity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    INFO
}
```

---

# 7. FindingType

```java
public enum FindingType {
    MAVEN_PLUGIN_OLD,
    MAVEN_JAVA_VERSION,
    DEPENDENCY_RISK,
    JDK_INTERNAL_API,
    JDK_DEPRECATED_API,
    SOURCE_PATTERN_RISK,
    LIBERTY_JVM_OPTION_RISK,
    LIBERTY_CONFIG_RISK,
    TEST_COVERAGE_LOW,
    ANALYSIS_ERROR
}
```

---

# 8. Analyzer API

```java
public interface Analyzer {

    String name();

    List<Finding> analyze(AnalyzerContext context);

}
```

---

# 9. Analyzer一覧

# 9.1 MavenAnalyzer

## 目的

pom.xmlを解析し、
Java21移行時のリスクを検出する。

## 検出対象

- maven.compiler.source
- maven.compiler.target
- maven.compiler.release
- 古いplugin version
- Java8系ライブラリ依存
- SNAPSHOT依存

## 実装方針

XMLパースベース。

将来的にMaven Model API移行可能な設計とする。

---

# 9.2 SourcePatternAnalyzer

## 目的

危険なコードパターンを簡易検出する。

## 検出対象

- sun.misc.
- com.sun.
- javax.xml.bind
- javax.xml.ws
- ThreadLocal
- setAccessible(true)
- ObjectInputStream
- SimpleDateFormat

## 実装方針

初期版は正規表現ベース。

AST解析はPhase2。

---

# 9.3 LibertyConfigAnalyzer

## 目的

Liberty設定ファイルを解析する。

## 対象ファイル

- server.xml
- jvm.options
- bootstrap.properties
- server.env

## 検出対象

- MaxPermSize
- PermSize
- UseConcMarkSweepGC
- illegal-access
- 古いfeature
- classloader設定

---

# 9.4 JdepsAnalyzer

## 目的

JDK内部API依存を検出する。

## 実装方針

jdepsを外部実行。

```bash
jdeps --jdk-internals
```

## 入力

- target/classes
- jar
- war

---

# 9.5 JdeprscanAnalyzer

## 目的

Java SE非推奨APIを検出する。

## 実装方針

jdeprscanを外部実行。

```bash
jdeprscan
```

---

# 10. Reporter

# 10.1 JsonReporter

出力:

```json
{
  "summary": {},
  "findings": []
}
```

---

# 10.2 MarkdownReporter

出力:

```markdown
# Java21 Migration Report
```

---

# 10.3 CsvReporter

CSV形式で出力。

---

# 11. CLI仕様

# 11.1 analyze

```bash
j21-migration analyze \
  --project ./sample-app
```

## 責務

- 全Analyzer実行
- レポート生成
- summary生成

---

# 11.2 check

```bash
j21-migration check
```

## 責務

- 閾値チェック
- CI用終了コード返却

---

# 11.3 init-config

```bash
j21-migration init-config
```

## 責務

- 設定ファイル雛形生成

---

# 12. 設定ファイル

ファイル名:

```text
j21-migration.yml
```

設定例:

```yaml
projectName: sample-app

java:
  targetVersion: 21

report:
  formats:
    - json
    - markdown
```

---

# 13. 解析フロー

```text
1. CLI引数読込
2. 設定読込
3. Mavenプロジェクト判定
4. 必要に応じてmvn package実行
5. Analyzer実行
6. Finding集約
7. Severity集計
8. Reporter出力
9. 終了コード返却
```

---

# 14. 終了コード

| Code | Meaning            |
| ---- | ------------------ |
| 0    | Success            |
| 1    | Threshold exceeded |
| 2    | Analysis error     |
| 3    | Config error       |

---

# 15. サンプルプロジェクト

```text
samples/
├── app-with-old-pom
├── app-with-internal-api
└── app-with-liberty-config
```

---

# 16. Phase計画

# Phase1

- Maven解析
- SourcePattern解析
- Liberty設定解析
- JSON/Markdown出力

# Phase2

- jdeps
- jdeprscan
- CSV
- CI統合

# Phase3

- OpenRewrite統合
- SARIF出力
- 自動変換

---

# 17. 非機能要件

- Java21
- Maven 3.9+
- Windows/Linux対応
- UTF-8前提
- CLIで完結
- CI利用可能
- メモリ消費を抑える
- 並列解析可能な設計

---

# 18. 技術スタック

| 用途            | 技術              |
| --------------- | ----------------- |
| CLI             | picocli           |
| JSON            | Jackson           |
| YAML            | SnakeYAML         |
| Logging         | SLF4J + Logback   |
| Test            | JUnit5            |
| Build           | Maven             |
| Static Analysis | jdeps / jdeprscan |

---

# 19. 将来拡張

- OpenRewrite
- HTML Report
- GitHub Actions
- Jenkins
- SARIF
- Migration Dashboard
- 複数リポジトリ横断集計
