import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.7.0" apply false
    kotlin("kapt") version "1.7.0" apply false
}

buildscript {
    repositories {
        mavenCentral()
    }
}

repositories {
    mavenCentral()
    mavenLocal()
}

subprojects {
    apply {
        plugin("kotlin")
        plugin("kotlin-kapt")
    }

    repositories {
        mavenCentral()
        mavenLocal()
    }

    group = "com.greencross"
    version = "1.0"

    val implementation by configurations
    dependencies {
        implementation(kotlin("reflect"))
    }

    tasks.withType<KotlinCompile> {
        kotlinOptions {
            freeCompilerArgs = listOf("-Xjsr305=strict")
        }
    }
}
