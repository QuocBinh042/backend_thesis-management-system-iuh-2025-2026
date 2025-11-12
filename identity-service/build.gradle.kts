plugins {
    alias(libs.plugins.protobuf)
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("identity-service.jar")
}
