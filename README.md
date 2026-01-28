# クリーンアーキテクチャと単体テストの学習用サンプル

## 📚 このリポジトリの目的

このリポジトリは、**クリーンアーキテクチャの構造と単体テストの書きやすさの関係**を理解するための学習用サンプルアプリケーションです。

### 学習目標

- ✅ クリーンアーキテクチャの構造をコードで理解できること
- ✅ Driver が「ある場合」と「ない場合」の違いを、単体テストの書きやすさ・書けなさで体感できること
- ✅ 実 DB や外部 API を使わずにテストできる理由を理解できること

### 重要な気づき

**「クリーンアーキテクチャはテストのための設計」**

このサンプルを通じて、以下のことを理解できるようになります：

- なぜクリーンアーキテクチャでは「インターフェース」が重要なのか
- なぜ「依存関係の逆転」がテストを書きやすくするのか
- Driver を分離すると、なぜモックに差し替えられるのか

---

## 🏗️ クリーンアーキテクチャとは

クリーンアーキテクチャは、**依存関係の方向を制御する設計原則**です。

### 基本的な考え方

1. **レイヤーを分離する**
   - ドメイン層（ビジネスロジック）
   - ユースケース層（アプリケーションロジック）
   - インターフェース層（Port）
   - 実装層（Driver）

2. **依存関係の方向を制御する**
   - 内側の層は外側の層に依存しない
   - 外側の層は内側の層のインターフェースを実装する
   - これにより、**依存関係が逆転**する

3. **テストを書きやすくする**
   - 内側の層（UseCase）はインターフェースに依存する
   - テスト時は、実装をモックに差し替えられる
   - 実 DB や外部 API を使わずにテストできる

### レイヤー構成

```
┌─────────────────────────────────────┐
│  Driver層（外側）                   │
│  - DB実装、外部API実装              │
│  - インターフェースを実装           │
└──────────────┬──────────────────────┘
               │ 実装
┌──────────────▼──────────────────────┐
│  Port層（インターフェース）         │
│  - UseCaseが必要な操作を定義        │
└──────────────┬──────────────────────┘
               │ 依存
┌──────────────▼──────────────────────┐
│  UseCase層（アプリケーションロジック）│
│  - ビジネスロジックを実行            │
└──────────────┬──────────────────────┘
               │ 依存
┌──────────────▼──────────────────────┐
│  Domain層（ビジネスルール）         │
│  - エンティティ、ビジネスルール     │
└─────────────────────────────────────┘
```

---

## ❌ Driver がない場合の問題点

このリポジトリでは、`com.example.bad` パッケージに「Driver がない構成（悪い例）」を実装しています。

### 構成

```
bad/
├── domain/
│   └── User.kt              # エンティティ
├── usecase/
│   └── RegisterUserUseCase.kt  # UseCase（FakeDatabaseに直接依存）
└── driver/
    └── FakeDatabase.kt      # DB実装（UseCaseが直接使用）
```

### 問題点

1. **UseCase が具象クラスに直接依存している**
   ```kotlin
   class RegisterUserUseCase(
       private val database: FakeDatabase  // 具象クラスに依存
   )
   ```

2. **テスト時に実際の DB 処理が実行される**
   - `FakeDatabase` が実際にデータを保存する
   - テストごとに `database.clear()` を呼ぶ必要がある
   - テストが遅くなる可能性がある

3. **モックに差し替えられない**
   - 「`save()` が呼ばれたか」を直接検証できない
   - データベースの状態を確認するしかない（間接的な検証）

4. **テストの独立性が保てない**
   - テストの実行順序によって結果が変わる可能性がある
   - 並列実行が困難

5. **テストの意図が曖昧になる**
   - UseCase のテストなのか、DB のテストなのか分かりにくい
   - テストが失敗したとき、原因が UseCase なのか DB なのか判断しにくい

### テストコードの例

```kotlin
@Test
fun `正常系：ユーザー名が有効な場合、登録に成功する`() {
    // 【問題】テストのたびにDBを初期化する必要がある
    database = FakeDatabase()
    useCase = RegisterUserUseCase(database)
    
    val result = useCase.execute("田中太郎")
    
    // 【問題】UseCaseの動作確認なのに、DBの状態を確認している
    assertEquals(1, database.count())
    val savedUser = database.findById(result.getOrNull()!!)
    assertNotNull(savedUser)
}
```

---

## ✅ Driver がある場合のメリット

このリポジトリでは、`com.example.good` パッケージに「Driver がある構成（クリーンアーキテクチャ）」を実装しています。

### 構成

```
good/
├── domain/
│   └── User.kt              # エンティティ
├── usecase/
│   └── RegisterUserUseCase.kt  # UseCase（インターフェースに依存）
├── port/
│   └── UserRepository.kt   # インターフェース（Port層）
└── driver/
    └── FakeDatabase.kt      # DB実装（インターフェースを実装）
```

### メリット

1. **UseCase がインターフェースに依存している**
   ```kotlin
   class RegisterUserUseCase(
       private val userRepository: UserRepository  // インターフェースに依存
   )
   ```

2. **テスト時に実 DB 処理が実行されない**
   - `UserRepository` をモックに差し替えられる
   - テストが高速で、副作用がない

3. **モックに差し替えられる**
   - 「`save()` が呼ばれたか」を直接検証できる（`verify()` を使用）
   - テストの意図が明確になる

4. **テストの独立性が保てる**
   - 各テストが独立しており、実行順序に依存しない
   - 並列実行が可能

5. **UseCase の動作に集中できる**
   - DB の実装詳細を気にする必要がない
   - 「UseCase が正しく動作するか」だけに集中できる

### テストコードの例

```kotlin
@Test
fun `正常系：ユーザー名が有効な場合、登録に成功する`() {
    // 【メリット】モックを作成するだけ（実DBは不要）
    val mockRepository = mockk<UserRepository>(relaxed = true)
    val useCase = RegisterUserUseCase(mockRepository)
    
    val result = useCase.execute("田中太郎")
    
    // 【メリット】「save()が呼ばれたか」を直接検証できる
    verify(exactly = 1) {
        mockRepository.save(any())
    }
}
```

---

## 🔍 単体テスト観点での違い

### Driver なし構成のテスト

| 項目 | 状況 |
|------|------|
| 実 DB 処理の実行 | ✅ 実行される（副作用がある） |
| モックへの差し替え | ❌ できない |
| テストの速度 | ⚠️ 遅い可能性がある |
| テストの独立性 | ❌ 保てない（状態のリセットが必要） |
| 検証の方法 | 間接的（DB の状態を確認） |
| テストの意図 | 曖昧（UseCase のテストなのか DB のテストなのか） |

### Driver あり構成のテスト

| 項目 | 状況 |
|------|------|
| 実 DB 処理の実行 | ❌ 実行されない（モックを使用） |
| モックへの差し替え | ✅ できる |
| テストの速度 | ✅ 高速 |
| テストの独立性 | ✅ 保てる |
| 検証の方法 | 直接的（`verify()` で検証） |
| テストの意図 | 明確（UseCase の動作に集中） |

---

## 📁 ディレクトリ構成

```
clean-architecture-testing-sample-kotlin/
├── build.gradle.kts              # Gradle設定
├── settings.gradle.kts            # Gradle設定
├── README.md                      # このファイル
│
├── src/
│   ├── main/
│   │   └── kotlin/
│   │       └── com/
│   │           └── example/
│   │               ├── Main.kt                    # CLI実行用
│   │               │
│   │               ├── bad/                       # Driverなし構成（悪い例）
│   │               │   ├── domain/
│   │               │   │   └── User.kt
│   │               │   ├── usecase/
│   │               │   │   └── RegisterUserUseCase.kt
│   │               │   └── driver/
│   │               │       └── FakeDatabase.kt
│   │               │
│   │               └── good/                      # Driverあり構成（クリーンアーキ）
│   │                   ├── domain/
│   │                   │   └── User.kt
│   │                   ├── usecase/
│   │                   │   └── RegisterUserUseCase.kt
│   │                   ├── port/
│   │                   │   └── UserRepository.kt  # インターフェース
│   │                   └── driver/
│   │                       └── FakeDatabase.kt
│   │
│   └── test/
│       └── kotlin/
│           └── com/
│               └── example/
│                   ├── bad/
│                   │   └── usecase/
│                   │       └── RegisterUserUseCaseTest.kt
│                   └── good/
│                       └── usecase/
│                           └── RegisterUserUseCaseTest.kt
```

---

## 🚀 実行・確認手順

### 前提条件

- Java 11 以上がインストールされていること
- Kotlin は Gradle 経由で自動的にダウンロードされます

### 1. アプリケーションの実行

```bash
# Gradle Wrapperを使用して実行
./gradlew run

# または、Gradleがインストールされている場合
gradle run
```

実行すると、以下のような出力が表示されます：

```
============================================================
クリーンアーキテクチャ学習用サンプルアプリケーション
============================================================

【1. Driverなし構成（悪い例）の実行】
------------------------------------------------------------
正常系：ユーザー名「田中太郎」で登録
【DB処理】ユーザーを保存しました: 田中太郎 (ID: user_...)
  ✓ 登録成功: ID = user_...
異常系：ユーザー名「」（空文字）で登録
  ✗ 登録失敗: ユーザー名は空文字にできません
保存されたユーザー数: 1

【2. Driverあり構成（クリーンアーキテクチャ）の実行】
------------------------------------------------------------
正常系：ユーザー名「佐藤花子」で登録
【DB処理】ユーザーを保存しました: 佐藤花子 (ID: user_...)
  ✓ 登録成功: ID = user_...
異常系：ユーザー名「」（空文字）で登録
  ✗ 登録失敗: ユーザー名は空文字にできません
保存されたユーザー数: 1
```

### 2. テストの実行

```bash
# すべてのテストを実行
./gradlew test

# テスト結果を確認
./gradlew test --info
```

### 3. テスト結果の確認

テストが成功すると、以下のような出力が表示されます：

```
> Task :test

com.example.bad.usecase.RegisterUserUseCaseTest
  ✓ 正常系：ユーザー名が有効な場合、登録に成功する
  ✓ 異常系：ユーザー名が空文字の場合、登録に失敗する
  ✓ 異常系：ユーザー名が空白のみの場合、登録に失敗する
  ✓ ビジネスルール：登録時に保存処理が呼ばれることを確認

com.example.good.usecase.RegisterUserUseCaseTest
  ✓ 正常系：ユーザー名が有効な場合、登録に成功する
  ✓ 異常系：ユーザー名が空文字の場合、登録に失敗する
  ✓ 異常系：ユーザー名が空白のみの場合、登録に失敗する
  ✓ ビジネスルール：登録時に保存処理が呼ばれることを確認
  ✓ 詳細検証：保存されるユーザーの内容を検証

BUILD SUCCESSFUL
```

### 4. テストレポートの確認

```bash
# テストレポートを開く（HTML形式）
open build/reports/tests/test/index.html

# または、ブラウザで開く
# build/reports/tests/test/index.html
```

---

## 📖 どのテストを見ると何が分かるか

### Driver なし構成のテスト

**ファイル**: `src/test/kotlin/com/example/bad/usecase/RegisterUserUseCaseTest.kt`

このテストを見ると、以下の問題点が分かります：

1. **`setUp()` と `tearDown()` が必要**
   - テストのたびに DB を初期化・クリアする必要がある
   - これを忘れると、テストが不安定になる

2. **間接的な検証しかできない**
   ```kotlin
   // UseCaseの動作確認なのに、DBの状態を確認している
   assertEquals(1, database.count())
   val savedUser = database.findById(result.getOrNull()!!)
   ```

3. **「save()が呼ばれたか」を直接検証できない**
   - データベースの状態を確認するしかない
   - テストの意図が不明確

### Driver あり構成のテスト

**ファイル**: `src/test/kotlin/com/example/good/usecase/RegisterUserUseCaseTest.kt`

このテストを見ると、以下のメリットが分かります：

1. **モックの作成が簡単**
   ```kotlin
   val mockRepository = mockk<UserRepository>(relaxed = true)
   val useCase = RegisterUserUseCase(mockRepository)
   ```

2. **直接的な検証が可能**
   ```kotlin
   // 「save()が呼ばれたか」を直接検証できる
   verify(exactly = 1) {
       mockRepository.save(any())
   }
   ```

3. **詳細な検証も可能**
   ```kotlin
   // 保存されたユーザーの内容も検証できる
   verify {
       mockRepository.save(match { it.name == "田中太郎" })
   }
   ```

4. **テストの意図が明確**
   - UseCase の動作に集中できる
   - DB の実装詳細を気にする必要がない

---

## 🎯 まとめ

### 重要なポイント

1. **クリーンアーキテクチャはテストのための設計**
   - インターフェースを導入することで、テスト時にモックに差し替えられる
   - 実 DB や外部 API を使わずにテストできる

2. **Driver を分離するとモックできる理由**
   - UseCase がインターフェースに依存しているため、実装を差し替えられる
   - テスト時は、実装をモックに差し替えることで、副作用を排除できる

3. **依存関係の逆転が重要**
   - 内側の層（UseCase）が外側の層（Driver）のインターフェースに依存する
   - これにより、UseCase は Driver の実装詳細を知る必要がなくなる

### 次のステップ

1. **コードを読む**
   - `bad` パッケージと `good` パッケージのコードを比較する
   - 依存関係の違いを確認する

2. **テストを実行する**
   - 両方のテストを実行して、動作を確認する
   - テストコードを読んで、違いを理解する

3. **自分で試す**
   - テストコードを修正して、動作を確認する
   - 新しいテストケースを追加する

4. **実践に活かす**
   - 実際のプロジェクトで、この原則を適用する
   - テストが書きやすくなることを実感する

---

## 📝 ライセンス

このサンプルは学習目的で作成されています。自由に使用・改変してください。

---

## 🤝 貢献

このサンプルを改善する提案や、バグ報告は歓迎します。Issue や Pull Request をお気軽に作成してください。
