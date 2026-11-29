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
    // C++ 소스와 대체 헤더 변경 시 테스트 재실행
    inputs.files(fileTree("src/main/cpp"), fileTree("src/test/cpp"), fileTree("../judge/cpp-include"))
        .withPropertyName("cppSources")
}
