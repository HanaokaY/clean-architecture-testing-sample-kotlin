package com.example.good.usecase

import com.example.good.domain.User
import com.example.good.port.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.*
import org.junit.Test

/**
 * RegisterUserUseCaseの単体テスト（Driverあり構成 - クリーンアーキテクチャ）
 * 
 * 【このテストが楽な理由】
 * 
 * 1. 実DB処理が実行されない
 *    → UserRepositoryをモックに差し替えているため、実際のDB処理は実行されない
 *    → テストが高速で、副作用がない
 * 
 * 2. モックに差し替えられる
 *    → 「save()が呼ばれたか」を直接検証できる（verify()を使用）
 *    → テストの意図が明確になる
 * 
 * 3. テストの独立性が保てる
 *    → 各テストが独立しており、実行順序に依存しない
 *    → 並列実行が可能
 * 
 * 4. UseCaseの動作に集中できる
 *    → DBの実装詳細を気にする必要がない
 *    → 「UseCaseが正しく動作するか」だけに集中できる
 * 
 * 【MockKの使い方】
 * - mockk<UserRepository>()：UserRepositoryのモックを作成
 * - every { ... }：モックの動作を定義
 * - verify { ... }：メソッドが呼ばれたかを検証
 */
class RegisterUserUseCaseTest {
    
    @Test
    fun `正常系：ユーザー名が有効な場合、登録に成功する`() {
        // 【メリット】モックを作成するだけ（実DBは不要）
        val mockRepository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUserUseCase(mockRepository)
        
        // 実行
        val result = useCase.execute("田中太郎")
        
        // 検証：UseCaseの戻り値を確認
        assertTrue(result.isSuccess)
        assertNotNull(result.getOrNull())
        
        // 【メリット】「save()が呼ばれたか」を直接検証できる
        // 実DBの状態を確認する必要がない
        verify(exactly = 1) {
            mockRepository.save(any())
        }
        
        // 【メリット】保存されたユーザーの内容も検証できる
        verify {
            mockRepository.save(match { it.name == "田中太郎" })
        }
    }
    
    @Test
    fun `異常系：ユーザー名が空文字の場合、登録に失敗する`() {
        // 【メリット】モックの設定が簡単（何も設定しなくて良い）
        val mockRepository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUserUseCase(mockRepository)
        
        // 実行
        val result = useCase.execute("")
        
        // 検証：UseCaseの戻り値を確認
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("ユーザー名は空文字にできません", result.exceptionOrNull()?.message)
        
        // 【メリット】「save()が呼ばれなかった」ことを直接検証できる
        // 実DBの状態を確認する必要がない
        verify(exactly = 0) {
            mockRepository.save(any())
        }
    }
    
    @Test
    fun `異常系：ユーザー名が空白のみの場合、登録に失敗する`() {
        val mockRepository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUserUseCase(mockRepository)
        
        // 実行
        val result = useCase.execute("   ")
        
        // 検証
        assertTrue(result.isFailure)
        
        // 【メリット】「save()が呼ばれなかった」ことを直接検証
        verify(exactly = 0) {
            mockRepository.save(any())
        }
    }
    
    /**
     * 【メリット】このテストは書きやすい
     * 
     * 「save()が呼ばれたか」を直接検証できる。
     * 実DBの状態を確認する必要がない。
     * 
     * テストの意図が明確：「UseCaseが正しくsave()を呼んでいるか」
     */
    @Test
    fun `ビジネスルール：登録時に保存処理が呼ばれることを確認`() {
        val mockRepository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUserUseCase(mockRepository)
        
        // 実行
        val result = useCase.execute("佐藤花子")
        
        // 【メリット】直接的な検証が可能
        // 「save()が1回呼ばれたか」を明確に検証できる
        verify(exactly = 1) {
            mockRepository.save(any())
        }
        
        // 【メリット】保存されたユーザーの内容も検証できる
        verify {
            mockRepository.save(match { user ->
                user.name == "佐藤花子" && user.id.isNotBlank()
            })
        }
        
        assertTrue(result.isSuccess)
    }
    
    /**
     * 【メリット】より詳細な検証も可能
     * 
     * モックを使うことで、「どのような引数で呼ばれたか」も検証できる。
     */
    @Test
    fun `詳細検証：保存されるユーザーの内容を検証`() {
        val mockRepository = mockk<UserRepository>(relaxed = true)
        val useCase = RegisterUserUseCase(mockRepository)
        
        // 実行
        useCase.execute("山田次郎")
        
        // 【メリット】保存されたユーザーの詳細を検証できる
        val capturedUser = slot<User>()
        verify {
            mockRepository.save(capture(capturedUser))
        }
        
        assertNotNull(capturedUser.captured)
        assertEquals("山田次郎", capturedUser.captured.name)
        assertTrue(capturedUser.captured.id.startsWith("user_"))
    }
}
