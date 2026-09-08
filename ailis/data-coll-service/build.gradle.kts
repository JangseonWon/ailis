plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.idrsys.ailis"
version = "0.0.1-SNAPSHOT"
description = "data-coll-service"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenLocal()
    mavenCentral()
}

extra["springCloudVersion"] = "2025.0.0"

configurations.implementation {
    exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-log4j2")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // /actuator/prometheus 엔드포인트를 여는 레지스트리.
    // 공용 app-config 에 exposure.include: health,info,prometheus 와
    // metrics.tags.application 이 이미 있어 이 의존성만 추가하면 스크랩 대상이 된다.
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    implementation("io.github.oshai:kotlin-logging-jvm:7.0.0")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("org.springframework.integration:spring-integration-core")
    implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-fabric8")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-fabric8-leader")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.postgresql:r2dbc-postgresql")
    implementation("com.idrsys.comm-on:ko-r2dbc-lib:0.0.3")
    implementation("com.idrsys.comm-on:ko-batch-lib:0.0.3")
    implementation("com.idrsys.comm-on:event-lib:3.2.6.1-idr")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("io.projectreactor.kafka:reactor-kafka:1.3.23")
    implementation("org.springdoc:springdoc-openapi-starter-webflux-api:2.8.13")
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:2.8.13")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    environment("CONFIG_SERVER", "")
    systemProperty("spring.cloud.config.enabled", "false")
    systemProperty("spring.config.import", "")
}
