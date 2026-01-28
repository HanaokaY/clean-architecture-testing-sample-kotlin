package com.example.good.driver

import com.example.good.domain.User
import com.example.good.port.UserRepository

/**
 * 擬似データベースの実装（Driver層）
 * 
 * UserRepositoryインターフェースを実装している。
 * 実際のDBの代わりに、メモリ上でデータを保持する簡易的な実装。
 * 
 * 【クリーンアーキテクチャの原則】
 * Driver層は外側の層であり、UseCase（内側）のインターフェースを実装する。
 * これにより、UseCaseはDriverの実装詳細を知る必要がなくなる。
 * 
 * 【テスト時の扱い】
 * 単体テストでは、この実装ではなく、MockKで作成したモックを使用する。
 * そのため、この実装が実際に動くことはない（副作用がない）。
 */
class FakeDatabase : UserRepository {
    // メモリ上にデータを保持（実際のDBの代わり）
    private val storage = mutableMapOf<String, User>()
    
    /**
     * ユーザーを保存する
     * 
     * UserRepositoryインターフェースの実装。
     * 実際のDB処理を模擬している。
     */
    override fun save(user: User) {
        storage[user.id] = user
        println("【DB処理】ユーザーを保存しました: ${user.name} (ID: ${user.id})")
    }
    
    /**
     * ユーザーを取得する
     * 
     * UserRepositoryインターフェースの実装。
     */
    override fun findById(id: String): User? {
        return storage[id]
    }
    
    /**
     * テスト用：ストレージをクリアする
     * 
     * 注意：単体テストではこの実装は使わないため、
     * このメソッドを呼ぶ必要はない。
     */
    fun clear() {
        storage.clear()
    }
    
    /**
     * テスト用：保存されているユーザー数を取得
     */
    fun count(): Int {
        return storage.size
    }
}
