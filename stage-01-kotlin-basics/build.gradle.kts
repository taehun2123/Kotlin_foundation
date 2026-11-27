plugins {
    kotlin("jvm")
}

dependencies {
    testImplementation(project(":judge"))
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
