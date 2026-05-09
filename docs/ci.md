# CI Integration

Phase2 では GitHub Actions による継続的検証を行う。

## Workflow

定義ファイル:

- `.github/workflows/ci.yml`

実行内容:

1. Java 21 をセットアップする
2. `mvn test` を実行する
3. `init-config` で設定ファイルを生成する
4. `analyze` で sample project を解析する
5. JSON / Markdown / CSV レポート生成を確認する

## Purpose

- Maven multi-module ビルドが継続的に壊れていないことを確認する
- CLI コマンドが CI 環境で起動できることを確認する
- Phase2 の CSV 出力を含むレポート経路を継続的に確認する

## Notes

- `jdeps` / `jdeprscan` は sample project に成果物が無い場合はスキップ扱いとなる
- より現実的な外部コマンド検証は、将来的に dedicated sample build を追加して強化する
