package com.example

import com.example.bad.driver.FakeDatabase as BadFakeDatabase
import com.example.bad.usecase.RegisterUserUseCase as BadRegisterUserUseCase
import com.example.good.driver.FakeDatabase as GoodFakeDatabase
import com.example.good.usecase.RegisterUserUseCase as GoodRegisterUserUseCase

/**
 * CLI実行用のメインクラス
 * 
 * このアプリケーションは、クリーンアーキテクチャの理解を深めるためのサンプルです。
 * 「Driverなし構成」と「Driverあり構成」の両方を実行して、動作を確認できます。
 */
fun main() {
    println("=".repeat(60))
    println("クリーンアーキテクチャ学習用サンプルアプリケーション")
    println("=".repeat(60))
    println()
    
    // Driverなし構成（悪い例）の実行
    println("【1. Driverなし構成（悪い例）の実行】")
    println("-".repeat(60))
    runBadExample()
    println()
    
    // Driverあり構成（クリーンアーキテクチャ）の実行
    println("【2. Driverあり構成（クリーンアーキテクチャ）の実行】")
    println("-".repeat(60))
    runGoodExample()
    println()
    
    println("=".repeat(60))
    println("実行完了")
    println("=".repeat(60))
    println()
    println("【次のステップ】")
    println("1. テストを実行して、両方の構成の違いを確認してください")
    println("   コマンド: ./gradlew test")
    println()
    println("2. テストコードを読んで、以下の違いを理解してください")
    println("   - Driverなし構成: 実DB処理が実行される、モックに差し替えられない")
    println("   - Driverあり構成: モックに差し替えられる、テストが書きやすい")
    println()
    println("3. README.mdを読んで、クリーンアーキテクチャの理解を深めてください")
}

/**
 * Driverなし構成（悪い例）の実行
 * 
 * UseCaseがFakeDatabaseに直接依存しているため、
 * 実際のDB処理が実行される。
 */
private fun runBadExample() {
    val database = BadFakeDatabase()
    val useCase = BadRegisterUserUseCase(database)
    
    // 正常系
    println("正常系：ユーザー名「田中太郎」で登録")
    val result1 = useCase.execute("田中太郎")
    if (result1.isSuccess) {
        println("  ✓ 登録成功: ID = ${result1.getOrNull()}")
    } else {
        println("  ✗ 登録失敗: ${result1.exceptionOrNull()?.message}")
    }
    
    // 異常系
    println("異常系：ユーザー名「」（空文字）で登録")
    val result2 = useCase.execute("")
    if (result2.isSuccess) {
        println("  ✓ 登録成功: ID = ${result2.getOrNull()}")
    } else {
        println("  ✗ 登録失敗: ${result2.exceptionOrNull()?.message}")
    }
    
    println("保存されたユーザー数: ${database.count()}")
}

/**
 * Driverあり構成（クリーンアーキテクチャ）の実行
 * 
 * UseCaseがUserRepositoryインターフェースに依存しているため、
 * 実装を差し替えやすい。
 * ここではFakeDatabaseを使用しているが、テスト時はモックに差し替えられる。
 */
private fun runGoodExample() {
    val database = GoodFakeDatabase()
    val useCase = GoodRegisterUserUseCase(database)
    
    // 正常系
    println("正常系：ユーザー名「佐藤花子」で登録")
    val result1 = useCase.execute("佐藤花子")
    if (result1.isSuccess) {
        println("  ✓ 登録成功: ID = ${result1.getOrNull()}")
    } else {
        println("  ✗ 登録失敗: ${result1.exceptionOrNull()?.message}")
    }
    
    // 異常系
    println("異常系：ユーザー名「」（空文字）で登録")
    val result2 = useCase.execute("")
    if (result2.isSuccess) {
        println("  ✓ 登録成功: ID = ${result2.getOrNull()}")
    } else {
        println("  ✗ 登録失敗: ${result2.exceptionOrNull()?.message}")
    }
    
    println("保存されたユーザー数: ${database.count()}")
}
