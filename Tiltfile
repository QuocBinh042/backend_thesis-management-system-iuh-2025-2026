load('ext://helm_resource', 'helm_resource', 'helm_repo')
local_resource(
    'compile-java-common-library',
    'cd common-library && gradlew.bat compileJava',
    deps=['common-library/src', 'common-library/build.gradle.kts']
)

# Define the Helm repository for the Java application