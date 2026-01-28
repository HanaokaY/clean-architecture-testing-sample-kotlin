package com.example.bad.domain

/**
 * ユーザーエンティティ
 * 
 * ビジネスロジックの中心となるドメインオブジェクト。
 * このレイヤーは他のレイヤー（usecase、driver）に依存しない純粋なビジネスルールを表現する。
 */
data class User(
    val id: String,
    val name: String
) {
    /**
     * ユーザー名が有効かどうかを検証するビジネスルール
     * 
     * このルールはドメインの責務であり、他のレイヤーに依存しない。
     */
    fun isValid(): Boolean {
        return name.isNotBlank()
    }
}
