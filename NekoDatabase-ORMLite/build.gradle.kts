plugins {
    `java-library`
    `maven-publish`
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    withSourcesJar()
}

dependencies {
    api(project(":NekoDatabase-API"))
    implementation("com.j256.ormlite:ormlite-core:6.1")
    implementation("com.j256.ormlite:ormlite-jdbc:6.1")
    implementation("com.zaxxer:HikariCP:6.3.0")
    implementation("org.xerial:sqlite-jdbc:3.50.2.0")
    implementation("com.h2database:h2:2.3.232")
    implementation("com.mysql:mysql-connector-j:9.1.0")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.5.3")
    compileOnly("org.jetbrains:annotations:24.1.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

tasks.shadowJar {
    archiveClassifier.set("")
    mergeServiceFiles()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "NekoDatabase-ORMLite"
            artifact(tasks["shadowJar"])
        }
    }
    repositories {
        maven {
            name = "reposiliteReleases"
            url = uri(providers.gradleProperty("nekoDatabasePublishUrl").orElse("http://110.42.99.246:8080/releases").get())
            isAllowInsecureProtocol = true
            credentials {
                username = providers.gradleProperty("nekoMavenUser").orElse(providers.environmentVariable("NEKO_MAVEN_USER")).orNull
                password = providers.gradleProperty("nekoMavenToken").orElse(providers.environmentVariable("NEKO_MAVEN_TOKEN")).orNull
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}
