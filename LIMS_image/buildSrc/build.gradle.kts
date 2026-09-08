import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("java")
    `kotlin-dsl`
}

group = "com.gcgenome"
version = "1.0.0"

dependencies{
    implementation("org.springframework.boot:org.springframework.boot.gradle.plugin:3.0.0")
    implementation("io.spring.dependency-management:io.spring.dependency-management.gradle.plugin:1.1.0")
    implementation("org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:1.7.21")
    implementation("org.jetbrains.kotlin.plugin.spring:org.jetbrains.kotlin.plugin.spring.gradle.plugin:1.7.21")
}

repositories {
    mavenCentral()
    maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/GC-Genome/maven")
        credentials {
            username = project.findProperty("github_username") as String? ?: System.getenv("GITHUB_USERNAME")
            password = project.findProperty("github_password") as String? ?: System.getenv("GITHUB_TOKEN")
        }
    }
}


afterEvaluate {
    tasks.withType<KotlinCompile>(){
        kotlinOptions{
            languageVersion = "1.5" // gradle 플러그인 만들때 사용하는 kotlin 컴파일러. 문제가 gradle 플러그인 만들 때
            // 코틀린으로 컴파일하는데 이걸 또 build 스크립트에서 해당 플러그인 사용하는데 gradle 내부 컴파일러가 지원하는 버전
            // 아닐 수 있음. 그래서 플러그인이 사용하는 KotlinCompile 작업을 설정해야함.
            apiVersion = "1.5"  // gradle 라이브러리 버전. 위와 같은 이슈.
        }
    }
}

tasks.withType<KotlinCompile>(){
    kotlinOptions{
        languageVersion = "1.5"
        apiVersion = "1.5"
    }
}
