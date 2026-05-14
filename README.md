# j21-migration-tool

Java 8 から Java 21 への移行リスクを検出し、レポート化する Maven マルチモジュールの CLI ツールです。初期版は自動変換ではなく、解析、検出、レポート生成に特化しています。

## 目的

- Java 21 移行時のリスクを可視化する
- アプリごとの移行難易度を把握する
- 人手確認の漏れを減らす
- CI に組み込める終了コードを提供する

## 対象

- Maven プロジェクト
- Java 8 アプリケーション
- WAR/JAR プロジェクト
- Liberty 上で稼働する Web アプリ

## 構成

```text
j21-migration-tool
├── core
├── analyzers
├── reporters
├── cli
└── integration-tests
```

- `core`: 共通モデル、設定、実行コンテキスト
- `analyzers`: 各種リスク検出ロジック
- `reporters`: JSON / Markdown / CSV 出力
- `cli`: `analyze` `check` `init-config` の CLI
- `integration-tests`: サンプルプロジェクトを使った統合テスト

## 検出内容

現在の実装では、次の観点を検出します。

- Maven 設定
  - `maven.compiler.source` / `target` / `release` の Java 8 指定
  - 古い Maven Plugin バージョン
  - `javax.xml.bind` など移行リスクの高い依存
  - `SNAPSHOT` 依存
- ソースコード
  - `sun.misc.`
  - `com.sun.`
  - `javax.xml.bind`
  - `javax.xml.ws`
  - `setAccessible(true)`
  - `ObjectInputStream`
  - `ThreadLocal`
  - `SimpleDateFormat`
- Liberty 設定
  - `MaxPermSize`
  - `PermSize`
  - `UseConcMarkSweepGC`
  - `illegal-access`
  - `parentLast`
  - `servlet-2.5`
  - `javaee-7.0`
- 外部解析ツール
  - `jdeps --jdk-internals` による JDK 内部 API 使用検出
  - `jdeprscan --release 21` による非推奨 API 使用検出

## 前提条件

- Java 21
- Maven 3.9 以上を推奨
- `jdeps` / `jdeprscan` が利用可能な JDK 環境

## ビルド

```bash
mvn clean test
```

CLI を手元で起動する場合は、CI と同じく runtime 依存を展開して classpath を組み立てます。

```bash
mvn -pl cli -am package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=cli/target/deps
```

## 設定ファイル

デフォルト設定を生成します。

```bash
java -cp "cli/target/classes:core/target/classes:analyzers/target/classes:reporters/target/classes:cli/target/deps/*" \
  com.j21n.cli.J21MigrationApplication init-config --output j21-migration.yml --force
```

生成される設定:

```yaml
projectName: sample-app

java:
  targetVersion: 21

report:
  outputDirectory: build/j21-report
  formats:
    - JSON
    - MARKDOWN
    - CSV

check:
  failOnSeverity: HIGH
```

設定ファイルが存在しない場合でもデフォルト値で実行できます。

## 使い方

### 1. 解析

```bash
java -cp "cli/target/classes:core/target/classes:analyzers/target/classes:reporters/target/classes:cli/target/deps/*" \
  com.j21n.cli.J21MigrationApplication analyze \
  --project samples/app-with-old-pom \
  --config j21-migration.yml \
  --output-dir build/report \
  --format JSON,MARKDOWN,CSV
```

主なオプション:

- `--project`: 解析対象プロジェクトのルート。デフォルトは `.`。
- `--config`: 設定ファイル。デフォルトは `j21-migration.yml`。
- `--output-dir`: 出力先の上書き。
- `--format`: 出力形式。`JSON` `MARKDOWN` `CSV` をカンマ区切りで指定。
- `--project-name`: レポート上のプロジェクト名を上書き。

出力ファイル:

- `j21-report.json`
- `j21-report.md`
- `j21-report.csv`

### 2. CI 向けチェック

```bash
java -cp "cli/target/classes:core/target/classes:analyzers/target/classes:reporters/target/classes:cli/target/deps/*" \
  com.j21n.cli.J21MigrationApplication check \
  --project samples/app-with-old-pom \
  --config j21-migration.yml \
  --fail-on-severity HIGH
```

`check` は解析を実行し、しきい値以上の Findings が 1 件でもあれば失敗します。

### 3. 設定生成

```bash
java -cp "cli/target/classes:core/target/classes:analyzers/target/classes:reporters/target/classes:cli/target/deps/*" \
  com.j21n.cli.J21MigrationApplication init-config \
  --output j21-migration.yml
```

既存ファイルを上書きするには `--force` を付けます。

## 終了コード

- `0`: 成功
- `1`: しきい値超過
- `2`: 解析エラー
- `3`: 設定エラー

## レポート

- `JSON`: 他ツール連携向けの構造化出力
- `MARKDOWN`: サマリーと Findings 一覧を人が読みやすい形式で出力
- `CSV`: 集計や表計算向け

Markdown レポートには以下が含まれます。

- 総 Findings 数
- Severity 別件数
- Analyzer 別件数
- 各 Finding のファイル、行番号、メッセージ、推奨対応

## CI

GitHub Actions では以下を実施しています。

- Java 21 のセットアップ
- `mvn test`
- CLI runtime 依存の展開
- `init-config` 実行
- サンプルプロジェクトへの `analyze` 実行
- JSON / Markdown / CSV レポート生成確認

ワークフロー定義は [`.github/workflows/ci.yml`](.github/workflows/ci.yml) にあります。

## 制約

- 初期版は Maven プロジェクト前提です
- 自動リファクタリングは行いません
- Spring Boot 移行や Jakarta EE 移行は対象外です
- `jdeps` / `jdeprscan` は成果物が存在する場合に有効です

## 関連ドキュメント

- [`docs/design.md`](docs/design.md)
- [`docs/implementation-plan.md`](docs/implementation-plan.md)
- [`docs/ci.md`](docs/ci.md)
