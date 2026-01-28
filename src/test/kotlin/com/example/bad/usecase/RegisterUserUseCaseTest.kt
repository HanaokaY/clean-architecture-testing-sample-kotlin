package com.example.bad.usecase

import com.example.bad.driver.FakeDatabase
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * RegisterUserUseCaseの単体テスト（Driverなし構成）
 * 
 * 【このテストが辛い理由】
 * 
 * 1. 実際のDB処理が実行される
 *    → FakeDatabaseが実際にデータを保存するため、テストごとにクリアが必要
 *    → テストが遅くなる可能性がある（実際のDBなら確実に遅い）
 * 
 * 2. モックに差し替えられない
 *    → 「save()が呼ばれたか」を検証するのが難しい
 *    → データベースの状態を確認するしかない（間接的な検証）
 * 
 * 3. テストの意図が曖昧になる
 *    → UseCaseのテストなのか、DBのテストなのか分かりにくい
 *    → テストが失敗したとき、原因がUseCaseなのかDBなのか判断しにくい
 * 
 * 4. テストの独立性が保てない
 *    → テストの実行順序によって結果が変わる可能性がある
 *    → 並列実行が困難
 */
class RegisterUserUseCaseTest {
    private lateinit var database: FakeDatabase
    private lateinit var useCase: RegisterUserUseCase
    
    @Before
    fun setUp() {
        // 【問題】テストのたびにDBを初期化する必要がある
        // これを忘れると、前のテストの影響を受ける
        database = FakeDatabase()
        useCase = RegisterUserUseCase(database)
    }
    
    @After
    fun tearDown() {
        // 【問題】テスト後に必ずクリアする必要がある
        // これを忘れると、次のテストに影響する
        database.clear()
    }
    
    @Test
    fun `正常系：ユーザー名が有効な場合、登録に成功する`() {
        // 実行
        val result = useCase.execute("田中太郎")
        
        // 検証
        assertTrue(result.isSuccess)
        assertNotNull(result.getOrNull())
        
        // 【問題】UseCaseの動作確認なのに、DBの状態を確認している
        // これは間接的な検証で、意図が不明確
        assertEquals(1, database.count())
        val savedUser = database.findById(result.getOrNull()!!)
        assertNotNull(savedUser)
        assertEquals("田中太郎", savedUser?.name)
    }
    
    @Test
    fun `異常系：ユーザー名が空文字の場合、登録に失敗する`() {
        // 実行
        val result = useCase.execute("")
        
        // 検証
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("ユーザー名は空文字にできません", result.exceptionOrNull()?.message)
        
        // 【問題】DBの状態も確認する必要がある（副作用の確認）
        // UseCaseのテストなのに、DBの状態まで気にする必要がある
        assertEquals(0, database.count())
    }
    
    @Test
    fun `異常系：ユーザー名が空白のみの場合、登録に失敗する`() {
        // 実行
        val result = useCase.execute("   ")
        
        // 検証
        assertTrue(result.isFailure)
        assertEquals(0, database.count())
    }
    
    /**
     * 【問題】このテストは書きにくい
     * 
     * 「save()が呼ばれたか」を直接検証できない。
     * データベースの状態を確認するしかない。
     * 
     * もし、save()が呼ばれなかった場合、このテストは失敗するが、
     * その理由が「save()が呼ばれなかったから」なのか、
     * 「save()が正しく動作しなかったから」なのか判断しにくい。
     */
    @Test
    fun `ビジネスルール：登録時に保存処理が呼ばれることを確認`() {
        // 実行
        val result = useCase.execute("佐藤花子")
        
        // 【問題】間接的な検証しかできない
        // 「save()が呼ばれたか」を直接確認できない
        assertTrue(result.isSuccess)
        val savedUser = database.findById(result.getOrNull()!!)
        assertNotNull(savedUser)
        // これで「save()が呼ばれた」ことを確認しているが、間接的
    }
}
