plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.idrsys.ailis"
version = "0.0.1-SNAPSHOT"
description = "actionlog-service"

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
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    implementation("io.github.oshai:kotlin-logging-jvm:7.0.0")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("com.idrsys.comm-on:event-lib:3.2.6.1-idr")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("io.projectreactor.kafka:reactor-kafka:1.3.23")
    implementation("io.github.resilience4j:resilience4j-circuitbreaker")
    implementation("io.github.resilience4j:resilience4j-retry")
    implementation("io.github.resilience4j:resilience4j-kotlin")

    // /actuator/prometheus 를 여는 레지스트리. 공용 app-config에 이미
    // `management.endpoints.web.exposure.include: health,info,prometheus` 와
    // `management.metrics.tags.application` 이 설정돼 있어, 이 의존성만 있으면 엔드포인트가 바로 열린다.
    implementation("io.micrometer:micrometer-registry-prometheus")

    // 서킷브레이커/재시도 지표를 MeterRegistry에 붙인다.
    // 이 서비스는 resilience4j-spring-boot3 스타터가 아니라 개별 모듈(circuitbreaker/retry/kotlin)을 쓰므로
    // 레지스트리만 추가해서는 resilience4j 지표가 나오지 않는다(runtimeClasspath로 확인함).
    // 바인딩은 ResilienceConfig에서 직접 한다.
    implementation("io.github.resilience4j:resilience4j-micrometer:2.2.0")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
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
