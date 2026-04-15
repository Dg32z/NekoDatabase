plugins {
    `java-library`
    `maven-publish`
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    withSourcesJar()
}

dependencies {
    api(project(":NekoDatabase-API"))
    compileOnly("com.j256.ormlite:ormlite-core:6.1")
    compileOnly("com.j256.ormlite:ormlite-jdbc:6.1")
    compileOnly("com.zaxxer:HikariCP:6.3.0")
    compileOnly("org.xerial:sqlite-jdbc:3.50.2.0")
    compileOnly("com.h2database:h2:2.3.232")
    compileOnly("com.mysql:mysql-connector-j:9.1.0")
    compileOnly("org.mariadb.jdbc:mariadb-java-client:3.5.3")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "NekoDatabase-ORMLite"
            from(components["java"])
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
