# 레슨 01. 프로젝트 생성

> **요약** (기준일 2026-11-29)
>
> - start.spring.io 생성 결과를 기준으로 6단계 모듈을 구성하고, 버전은 Spring Boot 4.2.0, Kotlin 2.4.21로 확정
> - Kotlin 전용 설정은 3종: `plugin.spring`(Spring 어노테이션 클래스 open), `plugin.jpa`(엔티티 인자 없는 생성자와 open), `jackson-module-kotlin`(기본값 반영)
> - Spring Boot 4는 스타터 이름과 Jackson 패키지가 Spring Boot 3 자료와 다르므로 생성 파일의 좌표를 그대로 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | Spring Boot | 4.2.0 | start.spring.io 기본값 (2026-11-29) |
> | Kotlin | 2.4.21 | 루트 빌드와 같은 버전, `kotlin-stdlib` 2.4.21로 해석 |
> | 웹 스타터 | `spring-boot-starter-webmvc` | Spring Boot 3 자료: `spring-boot-starter-web` |
> | Jackson | 3.1.8, 패키지 `tools.jackson` | Spring Boot 3 자료: Jackson 2, 패키지 `com.fasterxml.jackson` |
> | 애플리케이션 시작 시간 | 1.518초 | `bootRun`, JDK 17, Apple M4 Pro |
>
> **다음 작업**: 그림의 3행을 위에서부터 읽고, 각 설정을 제거했을 때의 결과를 7절 퀴즈로 확인하십시오.

![Kotlin 설정 3종과 적용 결과](../images/01-kotlin-plugins.svg)

## 1. 프로젝트 생성: start.spring.io 요청 1회

**1-1. 프로젝트는 start.spring.io에 HTTP 요청 1회로 생성합니다.** 웹 화면에서 같은 항목을 선택해도 결과는 같습니다. 2026-11-29에 아래 명령으로 생성했습니다. `bootVersion`을 생략하면 기본값 4.2.0이 적용됩니다.

```bash
curl https://start.spring.io/starter.zip \
  -d type=gradle-project-kotlin -d language=kotlin \
  -d dependencies=web,validation,data-jpa,h2,postgresql \
  -d groupId=solvelog -d artifactId=solvelog -d packageName=solvelog \
  -d javaVersion=17 -o starter.zip
```

| 매개변수 | 값 | 의미 |
| --- | --- | --- |
| `type` | `gradle-project-kotlin` | Gradle Kotlin DSL 빌드 파일 |
| `language` | `kotlin` | Kotlin 소스, Kotlin 플러그인 3종 추가 |
| `dependencies` | `web,validation,data-jpa,h2,postgresql` | REST API, 입력 검증, JPA, 인메모리 DB, PostgreSQL 드라이버 |
| `packageName` | `solvelog` | 컴포넌트 스캔 기준 패키지 |
| `javaVersion` | `17` | 선택지 17, 21, 25, 27 중 로컬 JDK와 같은 값 |

**1-2. 생성된 파일은 Gradle Wrapper 4개를 제외하고 8개입니다.**

| 파일 | 내용 |
| --- | --- |
| `build.gradle.kts` | 플러그인 5개, 의존성 13개, 컴파일 옵션 |
| `settings.gradle.kts` | 프로젝트 이름 |
| `src/main/kotlin/solvelog/SolvelogApplication.kt` | `@SpringBootApplication` 클래스, `main` 함수 |
| `src/main/resources/application.properties` | `spring.application.name=solvelog` 1줄 |
| `src/test/kotlin/solvelog/SolvelogApplicationTests.kt` | 컨텍스트 로딩 테스트 1개 |
| `HELP.md`, `.gitignore`, `.gitattributes` | 참고 문서 링크, Git 설정 |

## 2. 생성 빌드 파일: 플러그인 5개, 의존성 13개

**2-1. 생성된 `plugins` 블록은 Kotlin 플러그인 3개와 Spring 플러그인 2개입니다.**

```kotlin
plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.spring") version "2.4.21"
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "2.4.21"
}
```

| 플러그인 | 역할 |
| --- | --- |
| `kotlin("jvm")` | Kotlin 소스 컴파일 |
| `kotlin("plugin.spring")` | Spring 어노테이션이 붙은 클래스를 open으로 컴파일 |
| `kotlin("plugin.jpa")` | 엔티티에 인자 없는 생성자 추가, open으로 컴파일 |
| `org.springframework.boot` | `bootRun`, `bootJar` 작업, Kotlin 컴파일에 `-java-parameters` 추가 |
| `io.spring.dependency-management` | Spring Boot BOM으로 의존성 버전 지정 |

**2-2. Spring Boot 4의 스타터 이름은 기술별로 나뉩니다.** 웹 스타터는 `spring-boot-starter-webmvc`이고, 테스트 스타터도 기술마다 1개씩 생성됩니다.

| 용도 | Spring Boot 4.2.0 좌표 | 비고 |
| --- | --- | --- |
| REST API | `spring-boot-starter-webmvc` | 내장 Tomcat 11.0.27 포함 |
| 입력 검증 | `spring-boot-starter-validation` | Hibernate Validator 9.1.6 |
| JPA | `spring-boot-starter-data-jpa` | Hibernate ORM 7.4.15 |
| JSON Kotlin 지원 | `tools.jackson.module:jackson-module-kotlin` | Jackson 3.1.8 |
| 웹 테스트 | `spring-boot-starter-webmvc-test` | `@WebMvcTest`, MockMvc |
| JPA 테스트 | `spring-boot-starter-data-jpa-test` | `@DataJpaTest`, `TestEntityManager` |
| 검증 테스트 | `spring-boot-starter-validation-test` | `spring-boot-starter-test`, 검증 스타터 묶음 |
| H2 콘솔 | `spring-boot-h2console` | 1-1절 요청에서 함께 생성 |

**2-3. 컴파일 옵션 2개는 생성 파일의 값을 그대로 사용합니다.** `-Xjsr305=strict`는 Java 라이브러리의 JSR-305 null 어노테이션을 Kotlin 타입 검사에 엄격하게 적용합니다. `-Xemit-jvm-type-annotations`는 타입 사용 위치의 어노테이션을 바이트코드에 기록합니다. `dependencies=web`만 지정하여 생성하면 두 번째 옵션은 생성되지 않습니다.

## 3. Kotlin 설정 3종: 컴파일 시점 2개, 실행 시점 1개

**3-1. `plugin.spring`은 Spring 어노테이션이 붙은 클래스를 open으로 컴파일합니다.** Kotlin 클래스는 기본 final이고([1단계 레슨 07](../../stage-01-kotlin-basics/lessons/07-classes-and-objects.md)), Spring은 `@Configuration`, `@Transactional` 클래스의 하위 클래스를 만들어 프록시로 사용합니다. Gradle 캐시의 `kotlin-allopen-compiler-plugin-embeddable-2.4.21.jar`에서 확인한 대상 어노테이션은 6개입니다. `@Service`, `@RestController`는 `@Component`를 메타 어노테이션으로 가지므로 대상에 포함됩니다.

| 어노테이션 | 이 모듈의 대상 클래스 |
| --- | --- |
| `@Component` | `SolveController`, `SolveService`, `ClockConfig`, `AcceptedImporter` 등 |
| `@Transactional` | `SolveService` |
| `@Async`, `@Cacheable`, `@Validated` | 없음 (7단계 레슨 06에서 `@Cacheable` 사용) |
| `@SpringBootTest` | 테스트 클래스 |

```text
$ javap -p -cp build/classes/kotlin/main solvelog.ClockConfig
public class solvelog.ClockConfig {
  public solvelog.ClockConfig();
  public java.time.Clock clock();
}
```

**3-2. 2026-11-29에 `plugin.spring`을 제거하고 테스트를 실행하면 컨텍스트 시작이 실패합니다.** 오류 메시지는 `@Configuration class 'ClockConfig' may not be final. Remove the final modifier to continue.`입니다. `@Configuration` 클래스는 `@Bean` 메서드 호출을 가로채는 CGLIB 하위 클래스로 등록되므로 final이면 등록할 수 없습니다.

**3-3. `plugin.jpa`는 Kotlin 2.4.21 기준으로 인자 없는 생성자 추가와 open 처리를 함께 적용합니다.** `kotlin-noarg-2.4.21` jar의 `KotlinJpaSubplugin`은 `noArg`와 `allOpen`에 `jpa` 프리셋(`Entity`, `Embeddable`, `MappedSuperclass`)을 등록합니다. 생성 파일에 `allOpen { annotation("jakarta.persistence.Entity") }` 블록이 없는 이유입니다. 단계 README 3-2절의 프록시 조건은 [`EntityDesignTest.kt`](../src/test/kotlin/solvelog/solve/EntityDesignTest.kt)로 검증하며 세부 내용은 [레슨 05](05-jpa-entities.md)에 있습니다.

```text
$ javap -p -cp build/classes/kotlin/main solvelog.solve.Solve
public class solvelog.solve.Solve {
  public solvelog.solve.Solve(int, java.lang.String, ..., java.lang.Long);
  public solvelog.solve.Solve();
  ...
```

**3-4. `jackson-module-kotlin`은 JSON을 data class 생성자로 변환할 때 Kotlin 기본값과 null 불가 타입을 반영합니다.** 모듈이 없는 Jackson 3 매퍼도 생성자 매개변수 이름으로 data class를 생성합니다. Spring Boot Gradle 플러그인이 `-java-parameters`를 추가하여 매개변수 이름이 바이트코드에 남기 때문입니다(`javap -v`의 `MethodParameters` 속성, 1단계 모듈 클래스에는 없음). 그러나 생략된 필드에 기본값을 적용하지 않고 null을 전달합니다.

| 요청 본문 | Kotlin 모듈 없음 | Kotlin 모듈 있음 |
| --- | --- | --- |
| `language` 생략 | `ValueInstantiationException` (생성자 null 검사 실패) | `language = "C++17"` |
| `problemId` 생략 | `MismatchedInputException` (Int에 null 대입) | `MismatchedInputException` (필수 생성자 속성 누락) |
| 선언하지 않은 필드 포함 | 무시 | 무시 |

Jackson 3은 선언하지 않은 필드를 기본으로 무시합니다. 위 표는 [`QuizAnswersTest.kt`](../src/test/kotlin/QuizAnswersTest.kt)의 레슨 01 테스트와 2026-11-29 실행 결과입니다.

## 4. 저장소 모듈 적용: 루트 선언 5줄, 모듈 빌드 파일 1개

**4-1. 플러그인 버전은 루트 [`build.gradle.kts`](../../build.gradle.kts)에 `apply false`로 선언합니다.** 루트 빌드가 Kotlin 플러그인 버전을 관리하므로 Spring 관련 플러그인 버전도 같은 위치에서 관리합니다. 모듈은 버전 없이 플러그인 ID만 선언합니다.

```kotlin
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.spring") version "2.4.21" apply false
    kotlin("plugin.jpa") version "2.4.21" apply false
    id("org.springframework.boot") version "4.2.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}
```

**4-2. 모듈 빌드 파일 [`stage-06-spring-boot/build.gradle.kts`](../build.gradle.kts)는 생성 파일에서 5곳을 변경했습니다.**

| 변경 | 생성 파일 | 저장소 모듈 | 이유 |
| --- | --- | --- | --- |
| 플러그인 버전 | 모듈에 버전 명시 | 버전 생략 | 루트에서 관리 |
| `java.toolchain` | `JavaLanguageVersion.of(17)` | 삭제 | 로컬 JDK 17, CI JDK 21 모두에서 빌드 |
| `repositories` | `mavenCentral()` | 삭제 | `settings.gradle.kts`에서 공통 지정 |
| H2 콘솔 | `spring-boot-h2console` | 삭제 | 사용하지 않음 |
| 단위 테스트 목 객체 | 없음 | `io.mockk:mockk:1.14.12` | 레슨 06 |

**4-3. 2026-11-29 `./gradlew :stage-06-spring-boot:dependencies` 결과의 주요 버전은 아래와 같습니다.** Spring Boot BOM이 Kotlin 표준 라이브러리 버전을 다르게 지정하지 않는지 확인한 결과, 전이 의존성의 2.1.21, 2.2.20, 2.2.21 요청이 모두 2.4.21로 해석되었습니다.

| 라이브러리 | 버전 |
| --- | --- |
| Spring Framework | 7.1.0 |
| Hibernate ORM | 7.4.15.Final |
| Hibernate Validator | 9.1.6.Final |
| Jackson | 3.1.8 |
| H2 | 2.5.252 |
| PostgreSQL JDBC | 42.7.14 |
| JUnit | 6.1.3 |
| MockK | 1.14.12 |

## 5. 진입점과 실행: runApplication 1줄

**5-1. [`SolvelogApplication.kt`](../src/main/kotlin/solvelog/SolvelogApplication.kt)의 `main` 함수가 컨텍스트를 시작합니다.** `runApplication<T>(*args)`는 Java의 `SpringApplication.run(T.class, args)`와 같은 동작의 Kotlin 확장 함수입니다. 최상위 `main` 함수는 파일 클래스 `SolvelogApplicationKt`로 컴파일되므로 시작 로그에도 이 이름이 표시됩니다.

**5-2. 아래 명령으로 실행하고 8080 포트 응답을 확인하십시오.** 종료는 `Ctrl+C`입니다.

```bash
./gradlew :stage-06-spring-boot:bootRun
```

```text
Tomcat started on port 8080 (http) with context path '/'
Started SolvelogApplicationKt in 1.518 seconds (process running for 1.634)
```

## 6. Java Spring과 비교: 프록시, 생성자, JSON

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 프록시 대상 클래스 | 기본 상속 가능 | 기본 final, `plugin.spring` 필요 |
| JPA 인자 없는 생성자 | 생성자 미작성 시 javac가 생성 | `plugin.jpa` 필요 |
| JSON 요청 객체 | 기본 생성자와 setter, 또는 record | data class와 `jackson-module-kotlin` |
| 진입점 | `SpringApplication.run(App.class, args)` | `runApplication<App>(*args)` |
| 빌드 스크립트 | Groovy 또는 Kotlin DSL | Kotlin DSL |

## 7. 퀴즈

**Q1.** `SolveService`(`@Service`)와 `SolveResponse`(data class) 중 바이트코드가 final인 클래스는 무엇입니까?

<details><summary>정답</summary>

`SolveResponse`입니다. Spring 어노테이션이 없으므로 `plugin.spring` 대상이 아니고 Kotlin 기본값인 final로 컴파일됩니다. `SolveService`는 `@Service`의 메타 어노테이션 `@Component` 때문에 open입니다.

</details>

**Q2.** Kotlin 모듈을 등록하지 않은 `JsonMapper.builder().build()`로 `language`가 없는 요청 본문을 `SolveCreateRequest`로 변환하면 어떤 결과가 나옵니까?

<details><summary>정답</summary>

`ValueInstantiationException`입니다. 기본값 `"C++17"`이 적용되지 않고 non-null 매개변수 `language`에 null이 전달되어 생성자의 null 검사가 실패합니다. Spring이 등록한 매퍼는 Kotlin 모듈이 있으므로 `"C++17"`이 적용됩니다.

</details>

**Q3.** `@Configuration object ObjectConfig { @Bean fun text() = "x" }`를 컨텍스트에 등록하면 어떤 결과가 나옵니까?

<details><summary>정답</summary>

`BeanDefinitionParsingException`이 발생합니다. 메시지는 `@Configuration class 'ObjectConfig' may not be final`입니다. Kotlin `object`는 final이고 `plugin.spring`이 open으로 변경하지 않습니다. `@Configuration`은 `class`에 붙이십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `plugin.spring` 누락 | 시작 시 `@Configuration class 'ClockConfig' may not be final` 오류 | 생성 파일의 `plugin.spring` 유지 |
| `@Configuration`을 `object`에 선언 | 같은 오류 (`may not be final`) | `class`로 선언 |
| `jackson-module-kotlin` 누락 | 기본값 미적용, 생략 필드로 객체 생성 실패 | `tools.jackson.module:jackson-module-kotlin` 추가 |
| 엔티티 open 처리를 위한 `allOpen` 블록 추가 | 결과 변화 없음, 설정 중복 | `plugin.jpa`만 사용 (Kotlin 2.4.21) |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| 1-1절 명령에서 `dependencies=web`만 지정하여 생성하고 `build.gradle.kts` 비교 | `plugin.jpa`, JPA 스타터, 테스트 스타터 2개, `-Xemit-jvm-type-annotations` 미생성 |
| `kotlin("plugin.spring")` 줄을 주석 처리하고 `./gradlew :stage-06-spring-boot:test --tests "solvelog.DiTest"` 실행 | 컨텍스트 시작 실패, `may not be final` 메시지 확인 후 원복 |
| `javap -p -cp stage-06-spring-boot/build/classes/kotlin/main solvelog.solve.SolveResponse` 실행 | `public final class` 출력 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `bootRun` 실행, 시작 로그 확인 | 2027-03-22 | 학습자 |
| 연습 과제 3개 | 2027-03-22 | 학습자 |
| [레슨 02. DI와 Bean](02-di-and-beans.md) | 2027-03-24 | 학습자 |
