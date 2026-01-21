# code-with-quarkus

このプロジェクトは、超音速・亜原子的なJavaフレームワークであるQuarkusを使用しています。

Quarkusについてもっと知りたい場合は、公式ウェブサイトをご覧ください: <https://quarkus.io/>

## 開発モードでアプリケーションを実行する

以下のコマンドを使用して、ライブコーディングを有効にした開発モードでアプリケーションを実行できます:

```shell script
./mvnw quarkus:dev
```

> **_注意:_** Quarkusには開発UI（Dev UI）が付属しており、開発モードでのみ <http://localhost:8080/q/dev/> でアクセスできます。

## アプリケーションのパッケージ化と実行

アプリケーションは以下のコマンドでパッケージ化できます:

```shell script
./mvnw package
```

これにより、`target/quarkus-app/` ディレクトリに `quarkus-run.jar` ファイルが生成されます。
これは _über-jar_ ではないことに注意してください。依存関係は `target/quarkus-app/lib/` ディレクトリにコピーされます。

アプリケーションは `java -jar target/quarkus-app/quarkus-run.jar` で実行できます。

_über-jar_ をビルドしたい場合は、以下のコマンドを実行してください:

**Windows コマンドプロンプト (cmd.exe):**
```shell script
mvnw package "-Dquarkus.package.jar.type=uber-jar"
```

**Windows PowerShell:**
```shell script
./mvnw package --% -Dquarkus.package.jar.type=uber-jar
```

**Linux/Mac:**
```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

_über-jar_ としてパッケージ化されたアプリケーションは、`java -jar target/*-runner.jar` で実行できます。

## ネイティブ実行可能ファイルの作成

以下のコマンドでネイティブ実行可能ファイルを作成できます:

```shell script
./mvnw package -Dnative
```

または、GraalVMがインストールされていない場合は、コンテナを使用してネイティブ実行可能ファイルをビルドできます:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

その後、ネイティブ実行可能ファイルを以下のコマンドで実行できます: `./target/code-with-quarkus-1.0.0-SNAPSHOT-runner`

ネイティブ実行可能ファイルのビルドについてもっと知りたい場合は、<https://quarkus.io/guides/maven-tooling> を参照してください。

## 関連ガイド

- REST ([ガイド](https://quarkus.io/guides/rest)): ビルド時処理とVert.xを利用したJakarta REST実装。この拡張機能は、quarkus-resteasy拡張機能や、それに依存する拡張機能とは互換性がありません。

## 提供されるコード

### REST

REST Webサービスを簡単に開始できます

[関連ガイドセクション...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
