# 翻訳APIアプリケーション 設計書

## 1. システム概要

### 1.1 目的
日本語テキストを英語に翻訳するREST APIサービスを提供する。DeepL APIとGoogle Generative AI APIの2つの翻訳エンジンをサポートする。

### 1.2 技術スタック
- **フレームワーク**: Quarkus 3.27.1
- **Java**: JDK 21
- **デプロイ**: コンテナ（Docker）
- **翻訳API**:
  - DeepL API
  - Google Generative AI SDK for Java

### 1.3 設計原則
- シンプルな実装（LangChain4Jは使用しない）
- 拡張性よりも可読性を優先
- 環境変数による設定管理

## 2. システムアーキテクチャ

### 2.1 アーキテクチャ図

```mermaid
graph TB
    Client[クライアント] -->|HTTP Request| API[REST API Layer]
    API -->|/transd| DeepLService[DeepL Translation Service]
    API -->|/transg| GoogleService[Google AI Translation Service]
    DeepLService -->|API Call| DeepLAPI[DeepL API]
    GoogleService -->|API Call| GoogleAPI[Google Generative AI API]
    Config[Environment Variables] -.->|API Keys| DeepLService
    Config -.->|API Keys| GoogleService
```

### 2.2 レイヤー構成

```
┌─────────────────────────────────────┐
│     REST API Layer                  │
│  - TranslationResource              │
└─────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────┐
│     Service Layer                   │
│  - DeepLTranslationService          │
│  - GoogleTranslationService         │
└─────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────┐
│     External API Integration        │
│  - DeepL API Client                 │
│  - Google Gen AI SDK                │
└─────────────────────────────────────┘
```

## 3. API仕様

### 3.1 エンドポイント一覧

| エンドポイント | メソッド | 説明 | 翻訳エンジン |
|--------------|---------|------|-------------|
| `/transd` | POST | 日本語→英語翻訳 | DeepL |
| `/transg` | POST | 日本語→英語翻訳 | Google Gen AI |

### 3.2 リクエスト仕様

#### 共通仕様
- **Content-Type**: `application/x-www-form-urlencoded` または `text/plain`
- **パラメータ**:
  - `text`: 翻訳対象の日本語テキスト（必須）

#### リクエスト例

**Form Data形式**:
```http
POST /transd HTTP/1.1
Content-Type: application/x-www-form-urlencoded

text=こんにちは、世界
```

**Plain Text形式**:
```http
POST /transd HTTP/1.1
Content-Type: text/plain

こんにちは、世界
```

### 3.3 レスポンス仕様

#### 成功時
- **Status Code**: 200 OK
- **Content-Type**: `text/plain; charset=UTF-8`
- **Body**: 翻訳された英語テキスト

```
Hello, world
```

#### エラー時
- **Status Code**: 
  - 400 Bad Request（パラメータ不正）
  - 500 Internal Server Error（翻訳API呼び出し失敗）
- **Content-Type**: `text/plain`
- **Body**: エラーメッセージ

```
Translation failed: Invalid API key
```

## 4. コンポーネント設計

### 4.1 REST APIレイヤー

#### TranslationResource
```java
@Path("/")
public class TranslationResource {
    
    @Inject
    DeepLTranslationService deeplService;
    
    @Inject
    GoogleTranslationService googleService;
    
    @POST
    @Path("/transd")
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED, MediaType.TEXT_PLAIN})
    @Produces(MediaType.TEXT_PLAIN)
    public String translateWithDeepL(@FormParam("text") String text);
    
    @POST
    @Path("/transg")
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED, MediaType.TEXT_PLAIN})
    @Produces(MediaType.TEXT_PLAIN)
    public String translateWithGoogle(@FormParam("text") String text);
}
```

**責務**:
- HTTPリクエストの受付
- パラメータのバリデーション
- 適切なサービスへの委譲
- レスポンスの返却

### 4.2 サービスレイヤー

#### DeepLTranslationService
```java
@ApplicationScoped
public class DeepLTranslationService {
    
    @ConfigProperty(name = "deepl.api.key")
    String apiKey;
    
    @ConfigProperty(name = "deepl.api.url", defaultValue = "https://api-free.deepl.com/v2/translate")
    String apiUrl;
    
    public String translate(String japaneseText);
}
```

**責務**:
- DeepL APIの呼び出し
- リクエスト/レスポンスの変換
- エラーハンドリング

#### GoogleTranslationService
```java
@ApplicationScoped
public class GoogleTranslationService {
    
    @ConfigProperty(name = "google.api.key")
    String apiKey;
    
    @ConfigProperty(name = "google.model", defaultValue = "gemini-pro")
    String model;
    
    public String translate(String japaneseText);
}
```

**責務**:
- Google Generative AI SDKの利用
- プロンプトの構築
- 翻訳結果の抽出
- エラーハンドリング

## 5. データフロー

### 5.1 DeepL翻訳フロー

```mermaid
sequenceDiagram
    participant Client
    participant Resource as TranslationResource
    participant Service as DeepLTranslationService
    participant API as DeepL API
    
    Client->>Resource: POST /transd (text=こんにちは)
    Resource->>Resource: Validate input
    Resource->>Service: translate(こんにちは)
    Service->>API: POST /v2/translate
    API-->>Service: Translation result
    Service-->>Resource: Hello
    Resource-->>Client: 200 OK (Hello)
```

### 5.2 Google AI翻訳フロー

```mermaid
sequenceDiagram
    participant Client
    participant Resource as TranslationResource
    participant Service as GoogleTranslationService
    participant SDK as Google Gen AI SDK
    
    Client->>Resource: POST /transg (text=こんにちは)
    Resource->>Resource: Validate input
    Resource->>Service: translate(こんにちは)
    Service->>Service: Build prompt
    Service->>SDK: generateContent(prompt)
    SDK-->>Service: Generated response
    Service->>Service: Extract translation
    Service-->>Resource: Hello
    Resource-->>Client: 200 OK (Hello)
```

## 6. 設定管理

### 6.1 環境変数

#### 必須設定
| 変数名 | 説明 | 例 |
|--------|------|-----|
| `DEEPL_API_KEY` | DeepL APIキー | `xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx` |
| `GOOGLE_API_KEY` | Google AI APIキー | `AIzaSyXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX` |

#### オプション設定
| 変数名 | 説明 | デフォルト値 |
|--------|------|-------------|
| `DEEPL_API_URL` | DeepL APIエンドポイント | `https://api-free.deepl.com/v2/translate` |
| `GOOGLE_MODEL` | Google AIモデル名 | `gemini-pro` |

### 6.2 application.properties
```properties
# DeepL Configuration
deepl.api.key=${DEEPL_API_KEY}
deepl.api.url=${DEEPL_API_URL:https://api-free.deepl.com/v2/translate}

# Google AI Configuration
google.api.key=${GOOGLE_API_KEY}
google.model=${GOOGLE_MODEL:gemini-pro}

# HTTP Client Configuration
quarkus.rest-client.logging.scope=request-response
quarkus.rest-client.logging.body-limit=1024
```

## 7. 依存関係

### 7.1 Maven依存関係

```xml
<!-- REST API -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest</artifactId>
</dependency>

<!-- REST Client for DeepL API -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest-client</artifactId>
</dependency>

<!-- JSON Processing -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest-jackson</artifactId>
</dependency>

<!-- Google Generative AI SDK -->
<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-aiplatform</artifactId>
    <version>3.x.x</version>
</dependency>
```

## 8. エラーハンドリング

### 8.1 エラーケース

| エラーケース | HTTPステータス | 対応 |
|-------------|---------------|------|
| テキストパラメータが空 | 400 | "Text parameter is required" |
| APIキーが未設定 | 500 | "API key not configured" |
| DeepL API呼び出し失敗 | 500 | "DeepL translation failed: {reason}" |
| Google AI API呼び出し失敗 | 500 | "Google translation failed: {reason}" |
| ネットワークエラー | 500 | "Network error: {reason}" |

### 8.2 例外処理戦略

```java
@Provider
public class TranslationExceptionMapper implements ExceptionMapper<Exception> {
    
    @Override
    public Response toResponse(Exception exception) {
        // ログ出力
        // 適切なHTTPステータスとメッセージを返却
    }
}
```

## 9. セキュリティ考慮事項

### 9.1 APIキー管理
- APIキーは環境変数から取得
- ソースコードにハードコーディングしない
- コンテナ実行時にシークレット管理システムから注入

### 9.2 入力検証
- テキスト長の制限（例: 5000文字）
- 不正な文字のサニタイズ
- SQLインジェクション対策（該当なし）

### 9.3 レート制限
- 外部API呼び出しのタイムアウト設定
- リトライロジックの実装（オプション）

## 10. デプロイメント

### 10.1 コンテナイメージ

#### Dockerfile例
```dockerfile
FROM registry.access.redhat.com/ubi9/openjdk-21:1.20

ENV LANGUAGE='en_US:en'

COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=185 target/quarkus-app/*.jar /deployments/
COPY --chown=185 target/quarkus-app/app/ /deployments/app/
COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/

EXPOSE 8080
USER 185

ENTRYPOINT ["java", "-jar", "/deployments/quarkus-run.jar"]
```

### 10.2 実行コマンド

```bash
# ビルド
./mvnw clean package

# コンテナイメージビルド
docker build -f src/main/docker/Dockerfile.jvm -t translation-api:latest .

# コンテナ実行
docker run -p 8080:8080 \
  -e DEEPL_API_KEY=your-deepl-key \
  -e GOOGLE_API_KEY=your-google-key \
  translation-api:latest
```

## 11. テスト戦略

### 11.1 単体テスト
- 各サービスクラスのモックテスト
- 正常系・異常系のカバレッジ

### 11.2 統合テスト
- REST APIエンドポイントのテスト
- 実際のAPI呼び出しをモック化

### 11.3 テストケース例

```java
@QuarkusTest
public class TranslationResourceTest {
    
    @Test
    public void testDeepLTranslation() {
        given()
            .formParam("text", "こんにちは")
        .when()
            .post("/transd")
        .then()
            .statusCode(200)
            .contentType(MediaType.TEXT_PLAIN);
    }
    
    @Test
    public void testEmptyText() {
        given()
            .formParam("text", "")
        .when()
            .post("/transd")
        .then()
            .statusCode(400);
    }
}
```

## 12. 実装順序

1. **環境設定**
   - pom.xmlへの依存関係追加
   - application.propertiesの設定

2. **サービスレイヤー実装**
   - DeepLTranslationService
   - GoogleTranslationService

3. **REST APIレイヤー実装**
   - TranslationResource

4. **エラーハンドリング**
   - ExceptionMapper実装

5. **テスト実装**
   - 単体テスト
   - 統合テスト

6. **コンテナ化**
   - Dockerfileの調整
   - ビルド・実行確認

## 13. 運用考慮事項

### 13.1 ログ出力
- リクエスト/レスポンスのログ
- エラー詳細のログ
- API呼び出し時間の記録

### 13.2 モニタリング
- ヘルスチェックエンドポイント（Quarkusデフォルト）
- メトリクス収集（オプション）

### 13.3 パフォーマンス
- 外部API呼び出しのタイムアウト: 30秒
- 同時リクエスト処理: Quarkusのデフォルト設定に依存

## 14. 制約事項

- LangChain4Jは使用しない
- 拡張性よりもシンプルさを優先
- 翻訳方向は日本語→英語のみ
- 認証・認可機能は含まない
- キャッシング機能は含まない
- バッチ翻訳機能は含まない

## 15. 今後の拡張可能性（参考）

本設計では拡張性を考慮しないが、将来的に以下の機能追加が考えられる：

- 他の言語ペアのサポート
- 翻訳結果のキャッシング
- バッチ翻訳API
- 認証・認可機能
- レート制限機能
- 翻訳履歴の保存