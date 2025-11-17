
subprojects {
    repositories {
        mavenCentral()
    }

    group = "vn.iuh.fit"
    version = "1.0.0"

    tasks.withType<JavaCompile> {
        sourceCompatibility = JavaVersion.VERSION_21.toString()
        targetCompatibility = JavaVersion.VERSION_21.toString()
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

}
