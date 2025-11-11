plugins {
    alias(libs.plugins.protobuf)
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("thesis-service.jar")
}
