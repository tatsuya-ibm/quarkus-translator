## アプリケーション概要
RESt APIによる日本語→英語翻訳機能。

## 技術要素
### プラットフォーム
- Quarkus
- JDK21
- コンテナ上で起動

### 翻訳API
- DeepL
- Google Gen AI SDK for Java

### 実装上の留意点
- LangChain4Jは使用しない。
- 拡張性を考慮する必要なく、シンプルな実装とする。
- APIキーは環境変数から取得する。

## アプリケーション機能
パラメータとして日本語のテキストを渡すと、PlainTextで英語のテキストを返す。

URLは次のとおりとする。
/transd
DeepLのAPIを使用して翻訳を行う

/transg
Google Gen AIのAPIを使用して翻訳を行う

