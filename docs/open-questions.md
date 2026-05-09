# Resolved Decisions Before Implementation

このファイルは、既存設計書だけでは実装時に判断がぶれる点に対して合意したデフォルト案を固定したもの。

## 1. MavenAnalyzer Rule Source

決定事項:

- ルールは Phase1 ではコード定数で持つ
- `maven-compiler-plugin`
- `maven-surefire-plugin`
- `maven-war-plugin`
- `maven-jar-plugin`
  を初期対象 plugin とする
- `SNAPSHOT` 依存は `LOW` とする
- 移行リスク依存は最小限の固定候補で開始する

## 2. SourcePatternAnalyzer Pattern Semantics

決定事項:

- `sun.misc.*`
- `com.sun.*`
- `javax.xml.bind`
- `javax.xml.ws`
- `setAccessible(true)`
- `ObjectInputStream`
  は常に検出する
- `ThreadLocal` と `SimpleDateFormat` は `LOW` で検出する
- コメント行や文字列リテラルの除外は Phase1 では行わない
- 初期版は誤検知を許容して実装単純性を優先する

## 3. LibertyConfigAnalyzer Rule Detail

決定事項:

- `MaxPermSize`
- `PermSize`
- `UseConcMarkSweepGC`
- `illegal-access`
  を固定検出対象とする
- `illegal-access` は `HIGH`
- `classloader` は `parentLast` を含む影響が大きい設定から始める
- 古い feature は少数の固定テーブルで開始する

## 4. CLI / Config Contract

決定事項:

- CLI オプションを YAML より優先する
- `check` はデフォルトで `HIGH` 以上 1 件以上を失敗とする
- `init-config` はデフォルトで上書きせず、`--force` のみ上書き可とする
- 出力先とレポート形式は CLI から上書き可能にする

## 5. Summary Schema

決定事項:

- JSON / Markdown で共通の summary モデルを持つ
- `totalFindings` と `severityCounts` を必須とする
- `analyzerCounts` は追加可能だが必須ではない
- 対象モジュール数は Phase1 対象外とする

## 6. External Command Boundary

決定事項:

- `jdeps` / `jdeprscan` 本体は Phase2 に送る
- 外部コマンド実行抽象 `CommandExecutor` は `core` に先行配置する

## 7. Test Data Strategy

決定事項:

- `samples/` は repository 配下の固定パスとして結合テストから参照する
- 統合テストは代表 Finding を中心に検証し、総件数への過度な依存は避ける
