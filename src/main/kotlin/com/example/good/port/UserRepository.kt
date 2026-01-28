package com.example.good.port

import com.example.good.domain.User

/**
 * ユーザーリポジトリのインターフェース（Port層）
 * 
 * 【クリーンアーキテクチャの核心】
 * このインターフェースは「UseCaseが何を必要としているか」を定義する。
 * UseCaseはこのインターフェースにのみ依存し、具体的な実装（Driver）には依存しない。
 * 
 * 【依存関係の逆転（Dependency Inversion Principle）】
 * - UseCase（内側）が UserRepository（インターフェース）に依存
 * - Driver（外側）が UserRepository（インターフェース）を実装
 * - これにより、UseCaseはDriverの実装詳細を知る必要がなくなる
 * 
 * 【テストのメリット】
 * このインターフェースがあることで、テスト時にMockKなどでモックに差し替えられる。
 * 実DBを使わずに、UseCaseの動作を検証できる。
 */
interface UserRepository {
    /**
     * ユーザーを保存する
     * 
     * UseCaseは「保存する」という行為だけを知っていればよく、
     * それがDBなのか、ファイルなのか、メモリなのかを知る必要はない。
     */
    fun save(user: User)
    
    /**
     * IDでユーザーを取得する
     */
    fun findById(id: String): User?
}
