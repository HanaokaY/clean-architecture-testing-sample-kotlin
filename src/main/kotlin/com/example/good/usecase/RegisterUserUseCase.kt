package com.example.good.usecase

import com.example.good.domain.User
import com.example.good.port.UserRepository

/**
 * ユーザー登録ユースケース（Driverあり構成 - クリーンアーキテクチャ）
 * 
 * 【クリーンアーキテクチャの原則】
 * UseCaseはインターフェース（UserRepository）にのみ依存している。
 * 具体的な実装（FakeDatabase）には依存していない。
 * 
 * 【メリット】
 * 1. テスト時にUserRepositoryをモックに差し替えられる
 *    → 実DBを使わずにテストできる
 *    → テストが高速で、副作用がない
 * 
 * 2. UseCaseの責務が明確になる
 *    → 「ビジネスロジックの実行」に集中できる
 *    → DBの実装詳細を知る必要がない
 * 
 * 3. 実装の変更に強い
 *    → DBが変更されても、UseCaseは変更不要
 *    → インターフェースが変わらない限り、影響を受けない
 * 
 * 【依存関係の方向】
 * UseCase（内側） → UserRepository（インターフェース） ← FakeDatabase（外側）
 * 依存関係が「内側から外側」ではなく、「外側から内側」に向いている（依存関係の逆転）
 */
class RegisterUserUseCase(
    // 【重要】インターフェースに依存している（具象クラスではない）
    private val userRepository: UserRepository
) {
    /**
     * ユーザーを登録する
     * 
     * ビジネスルール：
     * - ユーザー名が空文字の場合は登録できない
     * - 登録時に保存処理が呼ばれる
     * 
     * 【テスト時のメリット】
     * userRepositoryはモックに差し替えられるため、
     * 実際のDB処理は実行されない。
     * 「save()が呼ばれたか」を直接検証できる。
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
        
        // 【重要】インターフェース経由で呼び出している
        // テスト時は、この呼び出しをモックで検証できる
        userRepository.save(user)
        
        return Result.success(user.id)
    }
    
    private fun generateId(): String {
        return "user_${System.currentTimeMillis()}"
    }
}
