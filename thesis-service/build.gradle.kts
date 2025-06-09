import com.google.protobuf.gradle.id

plugins {
    java
    id("org.springframework.boot") version "3.4.5"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.google.cloud.tools.jib") version "3.4.5"
    id("com.google.protobuf") version "0.9.4"
}

group = "vn.fit.iuh"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
}

extra["springCloudVersion"] = "2024.0.0"
extra["springGrpcVersion"] = "0.8.0"

dependencies {
    dependencies {
        implementation("org.springframework.boot:spring-boot-starter-web")
        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
        implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
        implementation("org.springframework.boot:spring-boot-starter-actuator")
        compileOnly("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok")
        testImplementation("io.projectreactor:reactor-test")
        implementation("org.mapstruct:mapstruct:1.5.5.Final")
        annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")
        implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
//		implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-discoveryclient")
//		implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
        implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
        implementation("io.grpc:grpc-services:1.70.0")
        implementation("org.springframework.grpc:spring-grpc-spring-boot-starter")
        testImplementation("org.springframework.grpc:spring-grpc-test")
        implementation(project(":common-library"))
//		implementation("org.springframework.boot:spring-boot-starter-data-jpa")
        implementation("org.springframework.boot:spring-boot-starter-validation")
        implementation("org.mapstruct:mapstruct:1.5.5.Final")
        annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")
        developmentOnly("org.springframework.boot:spring-boot-devtools")

    }
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
        mavenBom("org.springframework.grpc:spring-grpc-dependencies:${property("springGrpcVersion")}")
    }
}

tasks.register("prepareKotlinBuildScriptModel") {

}

jib {
    from {
        image = "openjdk:17-jdk-slim"
    }
    to {
        image = "ms-thesis-service:latest"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
