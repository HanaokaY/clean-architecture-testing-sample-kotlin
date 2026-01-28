package com.example.bad.driver

import com.example.bad.domain.User

/**
 * 擬似データベース（Driver層）
 * 
 * 実際のDBの代わりに、メモリ上でデータを保持する簡易的な実装。
 * このクラスは「外部システム（DB）」を模擬している。
 * 
 * 【問題点】
 * この実装は実際にデータを保存するため、テスト時に副作用が発生する。
 * テストごとに状態がリセットされないと、テスト間で影響し合う可能性がある。
 */
class FakeDatabase {
    // メモリ上にデータを保持（実際のDBの代わり）
    private val storage = mutableMapOf<String, User>()
    
    /**
     * ユーザーを保存する
     * 
     * 実際のDB処理を模擬しているため、このメソッドを呼ぶと
     * 実際にデータが保存される（副作用がある）。
     */
    fun save(user: User) {
        storage[user.id] = user
        println("【DB処理】ユーザーを保存しました: ${user.name} (ID: ${user.id})")
    }
    
    /**
     * ユーザーを取得する
     */
    fun findById(id: String): User? {
        return storage[id]
    }
    
    /**
     * テスト用：ストレージをクリアする
     * 
     * テストのたびに呼ぶ必要があるが、これを忘れるとテストが不安定になる。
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
