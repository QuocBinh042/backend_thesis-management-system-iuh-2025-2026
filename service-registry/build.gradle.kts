dependencies {
    implementation(libs.spring.cloud.eureka.server)
}
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("service-registry.jar")
}
