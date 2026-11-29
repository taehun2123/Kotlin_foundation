plugins {
    kotlin("jvm")
    // 레슨 06: plugin.spring, plugin.jpa의 기반 플러그인
    kotlin("plugin.allopen")
    kotlin("plugin.noarg")
}

dependencies {
    // 레슨 06: Java 코드의 null 표시 어노테이션
    implementation("org.jspecify:jspecify:1.0.0")
    testImplementation(project(":judge"))
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// 레슨 06: 지정한 어노테이션이 붙은 클래스를 open으로 컴파일, 인자 없는 생성자 추가
allOpen {
    annotation("lesson06.ProxyTarget")
}
noArg {
    annotation("lesson06.EntityLike")
}

tasks.test {
    useJUnitPlatform()
    // C++ 소스와 대체 헤더 변경 시 테스트 재실행
    inputs.files(fileTree("src/main/cpp"), fileTree("src/test/cpp"), fileTree("../judge/cpp-include"))
        .withPropertyName("cppSources")
}

// 레슨 04, 05 측정: ./gradlew :stage-05-cpp-vs-kotlin:benchmark (macOS /usr/bin/time -l 사용)
tasks.register<JavaExec>("benchmark") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "lab.BenchmarkKt"
    workingDir = projectDir
}
