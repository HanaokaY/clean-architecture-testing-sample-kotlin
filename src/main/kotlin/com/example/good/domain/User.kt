package com.example.good.domain

/**
 * ユーザーエンティティ
 * 
 * ビジネスロジックの中心となるドメインオブジェクト。
 * このレイヤーは他のレイヤー（usecase、driver）に依存しない純粋なビジネスルールを表現する。
 * 
 * 【クリーンアーキテクチャの原則】
 * ドメイン層は最も内側の層であり、外部の層に一切依存しない。
 * これにより、ビジネスルールが技術的な詳細から独立して保たれる。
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
