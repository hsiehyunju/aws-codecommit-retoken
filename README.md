# AWS CodeCommit Retoken

一個用 Kotlin 撰寫的 CLI 工具，用來替 AWS CodeCommit 重新產生可用的臨時憑證，並自動設定 Git 使用 AWS CodeCommit credential helper。

這個工具會：

- 將你提供的 AWS access key / secret key 寫入指定的 AWS profile。
- 使用 `aws sts get-session-token` 產生 24 小時的臨時憑證。
- 將臨時憑證寫入 `${profile}-tmp` profile。
- 設定全域 Git credential helper，讓 Git 透過 `${profile}-tmp` 存取 AWS CodeCommit。
- 可選擇使用 MFA TOTP secret 自動產生 token code。

## 前置需求

- macOS
- Java 21
- AWS CLI，且 `aws` 指令必須在 `PATH` 中
- Git
- 可呼叫 `sts:GetSessionToken` 的 AWS access key / secret key
- 如果帳號強制 MFA，需要準備 IAM MFA device 名稱與 TOTP secret

可以先確認本機環境：

```bash
java -version
aws --version
git --version
```

## 參數說明

| 參數 | 必填 | 預設值 | 說明 |
| --- | --- | --- | --- |
| `--id` | 是 | 無 | AWS account ID，例如 `123456789012` |
| `--access-key` | 是 | 無 | AWS access key ID |
| `--secret-key` | 是 | 無 | AWS secret access key |
| `--region` | 否 | `ap-northeast-1` | AWS region |
| `--profile` | 否 | `auto-profile` | 用來保存原始 access key / secret key 的 AWS profile |
| `--mfa-user` | 否 | 無 | IAM MFA device 名稱，會組成 `arn:aws:iam::<account-id>:mfa/<mfa-user>` |
| `--mfa-secret` | 否 | 無 | MFA TOTP Base32 secret，用來自動產生 6 位數 token code |

臨時憑證會寫入 `${profile}-tmp`。例如 `--profile codecommit` 會產生 `codecommit-tmp`。

## 直接執行

使用 Gradle wrapper 直接執行：

```bash
./gradlew :app:run --args="--id 123456789012 --access-key YOUR_ACCESS_KEY --secret-key YOUR_SECRET_KEY"
```

指定 region 與 profile：

```bash
./gradlew :app:run --args="--id 123456789012 --region ap-northeast-1 --profile codecommit --access-key YOUR_ACCESS_KEY --secret-key YOUR_SECRET_KEY"
```

使用 MFA：

```bash
./gradlew :app:run --args="--id 123456789012 --region ap-northeast-1 --profile codecommit --access-key YOUR_ACCESS_KEY --secret-key YOUR_SECRET_KEY --mfa-user your.iam.user --mfa-secret YOUR_TOTP_SECRET"
```

執行成功後，程式會輸出 STS 回傳的臨時憑證資訊，並更新 AWS 與 Git 設定。

## 打包成可執行 jar

建立 fat jar：

```bash
./gradlew :app:shadowJar
```

產物位置：

```text
app/build/libs/codecommit-retoken-all.jar
```

使用 jar 執行：

```bash
java -jar app/build/libs/codecommit-retoken-all.jar \
  --id 123456789012 \
  --region ap-northeast-1 \
  --profile codecommit \
  --access-key YOUR_ACCESS_KEY \
  --secret-key YOUR_SECRET_KEY
```

使用 MFA：

```bash
java -jar app/build/libs/codecommit-retoken-all.jar \
  --id 123456789012 \
  --region ap-northeast-1 \
  --profile codecommit \
  --access-key YOUR_ACCESS_KEY \
  --secret-key YOUR_SECRET_KEY \
  --mfa-user your.iam.user \
  --mfa-secret YOUR_TOTP_SECRET
```

## 使用流程範例

1. 執行 retoken 產生臨時憑證。

```bash
java -jar app/build/libs/codecommit-retoken-all.jar \
  --id 123456789012 \
  --profile codecommit \
  --access-key YOUR_ACCESS_KEY \
  --secret-key YOUR_SECRET_KEY \
  --mfa-user your.iam.user \
  --mfa-secret YOUR_TOTP_SECRET
```

2. 使用 HTTPS URL clone 或 pull CodeCommit repository。

```bash
git clone https://git-codecommit.ap-northeast-1.amazonaws.com/v1/repos/YOUR_REPO_NAME
```

或在既有 repository 中：

```bash
git pull
```

Git 會透過 AWS CodeCommit credential helper 與 `codecommit-tmp` profile 取得認證。

## 這個工具會修改哪些設定

### AWS profile

程式會執行類似以下設定：

```bash
aws configure set aws_access_key_id <access-key> --profile <profile>
aws configure set aws_secret_access_key <secret-key> --profile <profile>
aws configure set region <region> --profile <profile>
```

接著會把 STS 臨時憑證寫入：

```text
<profile>-tmp
```

包含：

- `aws_access_key_id`
- `aws_secret_access_key`
- `aws_session_token`
- `region`

### Git 全域 credential helper

程式會重設全域 Git credential helper，並設定成：

```bash
git config --global --add credential.helper ""
git config --global --add credential.helper "!aws codecommit credential-helper --profile <profile>-tmp $@"
git config --global credential.UseHttpPath true
```

注意：這會影響你的全域 Git 設定。如果你的電腦上還有其他 Git credential helper，執行前建議先備份：

```bash
git config --global --get-all credential.helper
git config --global --get credential.UseHttpPath
```

## 開發指令

執行測試：

```bash
./gradlew :app:test
```

執行應用程式：

```bash
./gradlew :app:run --args="--id 123456789012 --access-key YOUR_ACCESS_KEY --secret-key YOUR_SECRET_KEY"
```

打包：

```bash
./gradlew :app:shadowJar
```

清除建置產物：

```bash
./gradlew clean
```

## 常見問題

### `AWS CLI not found`

代表系統找不到 `aws` 指令。請安裝 AWS CLI，並確認：

```bash
aws --version
```

可以正常執行。

### `Missing required argument`

代表缺少必要參數。最少需要提供：

```bash
--id <account-id> --access-key <access-key> --secret-key <secret-key>
```

### MFA 失敗

請確認：

- `--mfa-user` 是 IAM MFA device 名稱。
- `--mfa-secret` 是 Base32 TOTP secret，不是目前畫面上的 6 位數驗證碼。
- 本機時間準確，TOTP 對時間很敏感。

### 臨時憑證過期

目前 STS session token 有效時間為 86400 秒，也就是 24 小時。過期後重新執行 retoken 即可。

## 安全提醒

- 不要把 access key、secret key 或 MFA secret commit 到 Git。
- 建議使用權限最小化的 IAM user。
- 這個工具會把原始 access key / secret key 寫入本機 AWS credentials 檔案指定 profile，請確認你的本機環境是可信任的。
