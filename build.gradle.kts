plugins {
    kotlin("jvm") version "1.9.20"
    application
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // Kotlin標準ライブラリ
    implementation(kotlin("stdlib"))
    
    // テストフレームワーク
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.20")
    
    // MockK（モックライブラリ）
    testImplementation("io.mockk:mockk:1.13.8")
}

application {
    mainClass.set("com.example.MainKt")
}

tasks.test {
    useJUnit()
}
