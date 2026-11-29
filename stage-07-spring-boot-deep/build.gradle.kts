// 6단계 stage-06-spring-boot/build.gradle.kts 기준
// - JDK 툴체인 미지정: 로컬 JDK 17, CI JDK 21에서 빌드
// - 추가 의존성: 레슨 번호 주석 참고, 버전 미지정 항목은 Spring Boot 4.2.0 BOM 관리 버전
plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    // 레슨 03: Kotlin JDSL (Spring Boot 4 전용 모듈)
    implementation("com.linecorp.kotlin-jdsl:jpql-dsl:3.9.0")
    implementation("com.linecorp.kotlin-jdsl:jpql-render:3.9.0")
    implementation("com.linecorp.kotlin-jdsl:spring-data-jpa-boot4-support:3.9.0")
    // 레슨 04: Spring Security, JWT 발급과 검증 (Nimbus)
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    // 레슨 05: suspend Controller 실행에 reactor 연동 모듈 필요
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    // 레슨 06: 기본 Caffeine, redis 프로파일 Redis
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    // 레슨 08: Actuator, Prometheus 형식 지표
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    // 레슨 07: Docker가 없으면 컨테이너 테스트 건너뜀
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
    }
}

tasks.test {
    useJUnitPlatform { excludeTags("measure") }
}

// 레슨 08: Cloud Native Buildpacks 이미지 (./gradlew :stage-07-spring-boot-deep:bootBuildImage, Docker 필요)
tasks.bootBuildImage {
    imageName.set("solvelog:7")
    environment.set(mapOf("BP_JVM_VERSION" to "21"))
}

// 측정 전용 태스크: 응답 시간, 처리량을 표준 출력에 기록 (단정문 없음)
tasks.register<Test>("measure") {
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("measure") }
    // 측정 클래스마다 새 JVM: 앞 클래스의 JIT 예열 영향 제거
    forkEvery = 1
    testLogging { showStandardStreams = true }
    outputs.upToDateWhen { false }
}
