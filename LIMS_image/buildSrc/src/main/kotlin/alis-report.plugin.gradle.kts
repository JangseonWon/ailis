import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.jetbrains.kotlin.plugin.spring")
    id("org.springframework.boot")
    id("org.jetbrains.kotlin.jvm")
    id("io.spring.dependency-management")
}

group = "com.gcgenome"
version = "1.0.0"

repositories {
    mavenCentral()
}

extra["springCloudVersion"] = "2022.0.0"


dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}

tasks {
    test {
        useJUnitPlatform()
    }
    withType<KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
        kotlinOptions.freeCompilerArgs = listOf("-Xjsr305=strict")
    }
}
