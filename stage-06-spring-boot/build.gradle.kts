// start.spring.io 생성 파일 기준 (Spring Boot 4.2.0, 2026-11-29 생성)
// - JDK 툴체인 미지정: 로컬 JDK 17, CI JDK 21에서 빌드
// - plugin.spring: Spring 어노테이션 클래스 open 처리 (allOpen spring 프리셋)
// - plugin.jpa: @Entity, @Embeddable, @MappedSuperclass 클래스에 인자 없는 생성자 추가, open 처리 (Kotlin 2.4.21 기준 noArg, allOpen jpa 프리셋)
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
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("io.mockk:mockk:1.14.12")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
    }
}

tasks.test {
    useJUnitPlatform()
}
