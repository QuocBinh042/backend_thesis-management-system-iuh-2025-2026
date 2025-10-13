plugins {
    
}

subprojects {
    repositories {
        mavenCentral()
    }

    group = "vn.iuh.fit"
    version = "1.0.0"

    tasks.withType<JavaCompile> {
        sourceCompatibility = JavaVersion.VERSION_17.toString()
        targetCompatibility = JavaVersion.VERSION_17.toString()
    }
}
