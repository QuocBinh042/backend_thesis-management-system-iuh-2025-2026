import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
    alias(libs.plugins.protobuf) apply false
    `java-library` apply false
}

allprojects {
    group = "vn.iuh.fit"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}

subprojects {
    plugins.withId("java") {
        configure<JavaPluginExtension> {
            toolchain {
                languageVersion = JavaLanguageVersion.of(21)
            }
        }
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}

val springBootModules = listOf(
    "document-service",
    "identity-service",
    "thesis-service",
    "api-gateway",
    "notification-service",
    "service-registry"
)

configure(springBootModules.map { project(":$it") }) {
    apply(plugin = libs.plugins.spring.boot.get().pluginId)
    apply(plugin = libs.plugins.spring.dependency.management.get().pluginId)

    dependencies {
        add("compileOnly", libs.lombok)
        add("annotationProcessor", libs.lombok)
        add("testImplementation", libs.spring.boot.starter.test)
        add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }

    extensions.configure<DependencyManagementExtension>("dependencyManagement") {
        imports {
            mavenBom("org.springframework.cloud:spring-cloud-dependencies:${libs.versions.springCloud.get()}")
        }
    }
}

val commonLibraryConsumers = listOf("document-service", "identity-service", "thesis-service", "notification-service")
configure(commonLibraryConsumers.map { project(":$it") }) {
    dependencies {
        add("implementation", project(":common-library"))
    }
}

val eurekaClients = listOf("document-service", "identity-service", "thesis-service", "api-gateway", "notification-service")
configure(eurekaClients.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.spring.cloud.eureka.client)
        add("implementation", libs.spring.boot.starter.actuator)
    }
}

configure(listOf(project(":service-registry"))) {
    dependencies {
        add("implementation", libs.spring.boot.starter.actuator)
    }
}

val validationModules = listOf("document-service", "identity-service", "thesis-service")
configure(validationModules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.spring.boot.starter.validation)
    }
}

val webModules = listOf("document-service", "thesis-service", "notification-service")
configure(webModules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.spring.boot.starter.web)
    }
}

val webfluxModules = listOf("identity-service", "thesis-service")
configure(webfluxModules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.spring.boot.starter.webflux)
    }
}

val mapstructModules = listOf("document-service", "identity-service", "thesis-service")
configure(mapstructModules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.mapstruct)
        add("annotationProcessor", libs.mapstruct.processor)
    }
}

val grpcV2Modules = listOf("document-service", "identity-service")
configure(grpcV2Modules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.grpc.spring.boot.v2)
    }
}

configure(listOf(project(":thesis-service"))) {
    dependencies {
        add("implementation", libs.grpc.spring.boot.v3)
        add("implementation", libs.grpc.netty)
    }
}

val jacksonModules = listOf("document-service", "identity-service")
configure(jacksonModules.map { project(":$it") }) {
    dependencies {
        add("implementation", libs.jackson.datatype.jsr310)
    }
}

val reactorTestModules = listOf("identity-service", "thesis-service")
configure(reactorTestModules.map { project(":$it") }) {
    dependencies {
        add("testImplementation", libs.reactor.test)
    }
}

configure(listOf(project(":identity-service"))) {
    dependencies {
        add("implementation", libs.spring.boot.starter.security)
        add("implementation", libs.spring.boot.starter.oauth2.resource.server)
        add("implementation", libs.spring.boot.starter.data.mongodb.reactive)
        add("implementation", libs.spring.boot.starter.data.redis.reactive)
        add("implementation", libs.javax.annotation)
        add("testImplementation", libs.spring.security.test)
    }
}

configure(listOf(project(":thesis-service"))) {
    dependencies {
        add("implementation", libs.spring.boot.starter.data.mongodb)
        add("implementation", libs.spring.boot.starter.oauth2.resource.server)
    }
}

configure(listOf(project(":notification-service"))) {
    dependencies {
        add("implementation", libs.spring.boot.starter.mail)
        add("implementation", libs.spring.boot.starter.thymeleaf)
        add("implementation", libs.spring.boot.starter.oauth2.resource.server)
    }
}

configure(listOf(project(":api-gateway"))) {
    dependencies {
        add("implementation", libs.spring.boot.starter)
        add("implementation", libs.spring.boot.starter.gateway)
        add("implementation", libs.spring.boot.starter.data.redis.reactive)
        add("implementation", libs.caffeine)
    }
}

configure(listOf(project(":document-service"))) {
    dependencies {
        add("implementation", libs.caffeine)
    }
}
