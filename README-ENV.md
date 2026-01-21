# 環境変数の設定方法（Windows環境）

このアプリケーションは、`.env`ファイルから環境変数を自動的に読み込みます。

## セットアップ手順

### 1. .envファイルの作成

プロジェクトルートディレクトリで、`.env.template`をコピーして`.env`ファイルを作成します。

**PowerShellの場合:**
```powershell
Copy-Item .env.template .env
```

**コマンドプロンプトの場合:**
```cmd
copy .env.template .env
```

### 2. APIキーの設定

`.env`ファイルをテキストエディタで開き、実際のAPIキーを設定します。

```properties
# DeepL API Configuration
DEEPL_API_KEY=あなたのDeepL APIキー
# 無料版: https://api-free.deepl.com
# Pro版: https://api.deepl.com
DEEPL_SERVER_URL=https://api-free.deepl.com

# Google Generative AI Configuration
GOOGLE_API_KEY=あなたのGoogle APIキー
GOOGLE_MODEL=gemini-1.5-flash
```

**DeepL APIについて:**
- このアプリケーションは[DeepL公式Java SDK](https://github.com/DeepLcom/deepl-java)を使用しています
- 無料版APIキーを使用する場合は`DEEPL_SERVER_URL=https://api-free.deepl.com`
- Pro版APIキーを使用する場合は`DEEPL_SERVER_URL=https://api.deepl.com`
- APIキーは[DeepL API](https://www.deepl.com/pro-api)から取得できます

### 3. アプリケーションの起動

**開発モードで起動:**
```bash
./mvnw quarkus:dev
```

または

```bash
mvnw.cmd quarkus:dev
```

アプリケーション起動時に、`.env`ファイルが自動的に読み込まれます。

## 動作確認

起動ログで以下のメッセージが表示されることを確認してください：

```
INFO  [org.acm.EnvLoader] .env file loaded successfully
INFO  [org.acm.EnvLoader] DeepL API key is configured
INFO  [org.acm.EnvLoader] Google API key is configured
```

## APIのテスト

### DeepL翻訳のテスト

**PowerShell:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/transd" `
  -Method POST `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "text=こんにちは、世界"
```

**curl（Git Bashなど）:**
```bash
curl -X POST http://localhost:8080/transd \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "text=こんにちは、世界"
```

### Google AI翻訳のテスト

**PowerShell:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/transg" `
  -Method POST `
  -ContentType "text/plain" `
  -Body "こんにちは、世界"
```

**curl（Git Bashなど）:**
```bash
curl -X POST http://localhost:8080/transg \
  -H "Content-Type: text/plain" \
  -d "こんにちは、世界"
```

## トラブルシューティング

### .envファイルが見つからない場合

以下のような警告メッセージが表示されます：
```
WARN  [org.acm.EnvLoader] .env file not found. Using system environment variables or application.properties defaults.
```

この場合、`.env.template`から`.env`ファイルを作成してください。

### APIキーが設定されていない場合

以下のような警告メッセージが表示されます：
```
WARN  [org.acm.EnvLoader] DeepL API key is NOT configured
WARN  [org.acm.EnvLoader] Google API key is NOT configured
```

`.env`ファイルに正しいAPIキーが設定されているか確認してください。

## セキュリティに関する注意

- `.env`ファイルは`.gitignore`に含まれており、Gitリポジトリにコミットされません
- APIキーは絶対にGitリポジトリにコミットしないでください
- `.env.template`はAPIキーの例を含まないテンプレートファイルです

## 本番環境での使用

本番環境では、`.env`ファイルではなく、以下の方法で環境変数を設定することを推奨します：

1. **Dockerコンテナの場合:**
   ```bash
   docker run -p 8080:8080 \
     -e DEEPL_API_KEY=your-key \
     -e GOOGLE_API_KEY=your-key \
     translation-api:latest
   ```

2. **Kubernetesの場合:**
   Secretsを使用して環境変数を設定

3. **クラウドプラットフォームの場合:**
   各プラットフォームのシークレット管理機能を使用