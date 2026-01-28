package com.example.bad.usecase

import com.example.bad.domain.User
import com.example.bad.driver.FakeDatabase

/**
 * ユーザー登録ユースケース（Driverなし構成 - 悪い例）
 * 
 * 【問題点】
 * このUseCaseは、FakeDatabaseという具象クラスに直接依存している。
 * これにより以下の問題が発生する：
 * 
 * 1. テスト時に実際のDB処理が実行されてしまう
 *    → テストが遅い、副作用がある、テスト間で影響し合う
 * 
 * 2. FakeDatabaseをモックに差し替えられない
 *    → テストで「保存処理が呼ばれたか」を検証しにくい
 * 
 * 3. テストが複雑になる
 *    → FakeDatabaseの状態を毎回リセットする必要がある
 *    → テストの意図が「DBの動作確認」なのか「UseCaseの動作確認」なのか曖昧になる
 * 
 * この構成では、UseCaseの単体テストを書くことが困難になる。
 */
class RegisterUserUseCase(
    // 【問題】具象クラスに直接依存している
    private val database: FakeDatabase
) {
    /**
     * ユーザーを登録する
     * 
     * ビジネスルール：
     * - ユーザー名が空文字の場合は登録できない
     * - 登録時に保存処理が呼ばれる
     * 
     * 【テスト時の問題】
     * このメソッドをテストすると、database.save()が実際に実行される。
     * そのため、テストのたびにdatabase.clear()を呼ぶ必要がある。
     * また、「save()が呼ばれたか」を検証するのが難しい。
     */
    fun execute(name: String): Result<String> {
        // ビジネスルール：ユーザー名が空文字不可
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("ユーザー名は空文字にできません"))
        }
        
        val user = User(
            id = generateId(),
            name = name
        )
        
        // 【問題】実際のDB処理が実行される
        // テスト時にこの処理をモックに差し替えられない
        database.save(user)
        
        return Result.success(user.id)
    }
    
    private fun generateId(): String {
        return "user_${System.currentTimeMillis()}"
    }
}
