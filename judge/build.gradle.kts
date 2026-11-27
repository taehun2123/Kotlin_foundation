plugins {
    kotlin("jvm")
}

dependencies {
    api(platform("org.junit:junit-bom:6.1.3"))
    api("org.junit.jupiter:junit-jupiter-api")
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
