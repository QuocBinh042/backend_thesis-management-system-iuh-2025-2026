
subprojects {
    repositories {
        mavenCentral()
    }

    group = "vn.iuh.fit"
    version = "1.0.0"

    tasks.withType<JavaCompile> {
        sourceCompatibility = JavaVersion.VERSION_21.toString()
        targetCompatibility = JavaVersion.VERSION_21.toString()
    }
    tasks.withType<JavaCompile> {
    options.compilerArgs.add("-parameters")
    }

}
