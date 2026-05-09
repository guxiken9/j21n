# Java21 Migration Tool Implementation Plan

## 1. Goal

Phase1 では、Java8 から Java21 への移行リスクを安全に可視化する CLI の最小実用版を実装する。

初期版のゴールは以下。

- Maven プロジェクトを入力として解析できる
- Phase1 対象 Analyzer を実行できる
- Finding を共通モデルへ正規化できる
- JSON / Markdown レポートを出力できる
- CI で扱える終了コードを返せる

初期版では大規模自動変換、OpenRewrite 連携、CSV、`jdeps` / `jdeprscan` は扱わない。

## 2. Phase1 Scope

実装対象:

- `cli`
- `core`
- `analyzers`
  - `MavenAnalyzer`
  - `SourcePatternAnalyzer`
  - `LibertyConfigAnalyzer`
- `reporters`
  - `JsonReporter`
  - `MarkdownReporter`
- `integration-tests`
- `samples`

Phase1 対象外:

- `JdepsAnalyzer`
- `JdeprscanAnalyzer`
- `CsvReporter`
- 自動ソース変換
- Maven ライフサイクルの本格実行

## 3. Recommended Module Layout

```text
j21-migration-tool/
├── pom.xml
├── cli/
├── core/
├── analyzers/
├── reporters/
├── integration-tests/
├── samples/
└── docs/
```

各モジュール責務:

- `core`: 共通モデル、設定、Analyzer API、実行コンテキスト、共通ユーティリティ
- `analyzers`: 解析ロジック本体
- `reporters`: Finding 集約結果の出力
- `cli`: ユーザー入力、設定読込、Analyzer 実行制御、終了コード制御
- `integration-tests`: CLI 起点の結合確認

## 4. Delivery Order

### Step 1. Parent Project Bootstrap

実装内容:

- ルート `pom.xml`
- Java 21 / Maven multi-module 構成
- 各モジュールの依存関係定義
- JUnit5 / SLF4J / Jackson / SnakeYAML / picocli の整理

完了条件:

- `mvn test` が全モジュールを解決できる

### Step 2. Core Model

実装内容:

- `Finding`
- `FindingType`
- `Severity`
- `Analyzer`
- `AnalyzerContext`
- `ReportSummary`
- `ToolConfig` 相当の設定モデル
- `AnalysisResult` 相当の集約モデル

設計指針:

- Finding は Reporter 非依存
- Analyzer は stateless を基本とする
- 例外は可能な限り `ANALYSIS_ERROR` に変換する

完了条件:

- Analyzer と Reporter が `core` だけに依存してコンパイルできる

### Step 3. Config Loading

実装内容:

- `j21-migration.yml` 読込
- デフォルト値補完
- 設定バリデーション
- `init-config` 用ひな形生成

完了条件:

- 最低限の設定ファイルで CLI が起動できる
- 設定不備時に終了コード `3` を返せる

### Step 4. Phase1 Analyzers

実装内容:

- `MavenAnalyzer`
  - `pom.xml` 解析
  - Java8 向け compiler 設定検出
  - 古い plugin version 検出
  - リスク依存のルール化
  - SNAPSHOT 依存検出
- `SourcePatternAnalyzer`
  - 正規表現ベースのソース走査
  - ファイル / 行番号 / 該当文字列の採取
- `LibertyConfigAnalyzer`
  - `server.xml`, `jvm.options`, `bootstrap.properties`, `server.env` の走査
  - Java8 固有 / 廃止 JVM オプション検出

完了条件:

- 各 Analyzer の単体テストがある
- 解析失敗が全体異常終了ではなく Finding 化される

### Step 5. Reporters

実装内容:

- `JsonReporter`
- `MarkdownReporter`
- summary 集計
  - 総件数
  - Severity 別件数
  - Analyzer 別件数

完了条件:

- 同一 `AnalysisResult` から複数形式を出力できる

### Step 6. CLI Commands

実装内容:

- `analyze`
- `check`
- `init-config`

`analyze`:

- 設定読込
- 対象プロジェクト解決
- Analyzer 実行
- レポート生成

`check`:

- 閾値判定
- 終了コード `0` / `1` / `2` / `3`

`init-config`:

- 設定テンプレート出力

完了条件:

- サンプルプロジェクトに対して CLI 実行が通る

### Step 7. Integration Tests and Samples

実装内容:

- `samples/app-with-old-pom`
- `samples/app-with-internal-api`
- `samples/app-with-liberty-config`
- CLI 起点の統合テスト

完了条件:

- 代表的な Finding が再現できる
- レポート出力まで自動検証できる

## 5. Suggested Package Boundaries

例:

```text
core/src/main/java/.../model
core/src/main/java/.../config
core/src/main/java/.../api
core/src/main/java/.../context
analyzers/src/main/java/.../maven
analyzers/src/main/java/.../source
analyzers/src/main/java/.../liberty
reporters/src/main/java/.../json
reporters/src/main/java/.../markdown
cli/src/main/java/.../command
```

## 6. Testing Strategy

単体テスト:

- `Finding` 変換
- 設定読込
- 各 Analyzer のルール検出
- Reporter 出力整形

結合テスト:

- CLI から sample を解析
- 終了コード検証
- 出力ファイル検証

回帰観点:

- マルチモジュール Maven
- 解析対象ファイルが存在しない場合
- 壊れた XML / YAML
- 外部コマンド未導入時の扱い

## 7. Risks To Address During Implementation

- 依存関係リスクのルールセットを Phase1 の最小集合に絞る必要がある
- `ThreadLocal` / `SimpleDateFormat` の誤検知を Phase1 では許容する前提を維持する必要がある
- Liberty の古い feature ルールセットを小さく始める必要がある
- `mvn package` を Phase1 で本当に実行するかが未定

## 8. Locked Decisions

実装着手前に以下を固定する。

- CLI オプションは YAML 設定より優先する
- `init-config` は既存ファイルを上書きせず、`--force` 指定時のみ上書きする
- `check` のデフォルト閾値は `HIGH` 以上 1 件以上で失敗とする
- Phase1 summary は `totalFindings` と `severityCounts` を必須とし、`analyzerCounts` は実装可能なら含める
- `SNAPSHOT` 依存は `LOW` で報告する
- `ThreadLocal` と `SimpleDateFormat` は `LOW` で報告する
- `illegal-access` は `HIGH` で報告する
- Phase1 のルールは設定外部化せずコード定数で持つ
- `jdeps` / `jdeprscan` 本体は Phase2 に送るが、外部コマンド実行抽象は `core` に先行配置する

## 9. Definition of Done for Phase1

以下を満たした時点で Phase1 完了とする。

- Maven multi-module プロジェクトとしてビルド可能
- `analyze` が Phase1 Analyzer を実行できる
- JSON / Markdown レポートを出力できる
- `check` が閾値判定で CI 向け終了コードを返せる
- `init-config` で設定雛形を出力できる
- サンプルと統合テストが揃っている

## 10. Definition of Done for Phase2

以下を満たした時点で Phase2 完了とする。

- `JdepsAnalyzer` が build artifact に対して `jdeps --jdk-internals` を実行できる
- `JdeprscanAnalyzer` が build artifact に対して `jdeprscan` を実行できる
- 外部コマンド失敗を `ANALYSIS_ERROR` として扱える
- `CsvReporter` を CLI から出力できる
- `mvn test` で Phase2 の unit / integration test が通る
- CI workflow で `mvn test` と sample analyze が実行できる
