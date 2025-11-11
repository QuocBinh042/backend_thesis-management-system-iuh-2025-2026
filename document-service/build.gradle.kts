plugins {
    alias(libs.plugins.protobuf)
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

dependencies {
    implementation(libs.spring.boot.starter.data.jdbc)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.data.rest)
    runtimeOnly(libs.postgresql)
    implementation(libs.sfilter.jpa)
    implementation(libs.minio)
    implementation(libs.hypersistence)
}

tasks.withType<Test> {
    ignoreFailures = true
}
