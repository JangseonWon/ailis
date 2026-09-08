plugins {
    id("alis-report.plugin")
    id("maven-publish")
}

group = "com.gcgenome"
version = "1.1.4"


dependencies {
    testImplementation(kotlin("test"))
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.14.0")
}

java{
    targetCompatibility = JavaVersion.VERSION_11
    sourceCompatibility = JavaVersion.VERSION_11
    withSourcesJar()
}

tasks{
    compileKotlin {
        kotlinOptions.jvmTarget = "11"
        kotlinOptions.freeCompilerArgs = listOf("-Xjsr305=strict")
    }
    jar {
        archiveClassifier.set("")
    }
    bootJar{
        isEnabled = false
    }
}

publishing {
    repositories{
        publications {
            create<MavenPublication>("library") {
                from(components["java"])
                artifactId = "alis-report-api"
            }
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/GC-Genome/maven")
                credentials {
                    username = project.findProperty("github_username") as String? ?: System.getenv("GITHUB_USERNAME")
                    password = project.findProperty("github_password") as String? ?: System.getenv("GITHUB_TOKEN")
                }
            }
        }
    }
}
