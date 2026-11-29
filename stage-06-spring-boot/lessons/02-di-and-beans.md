# 레슨 02. DI와 Bean

> **요약** (기준일 2026-11-29)
>
> - Bean 정의 출처는 컴포넌트 스캔, `@Bean` 메서드, 속성 클래스 스캔, Spring Data, 자동 구성의 5종
> - 주 생성자가 1개이면 `@Autowired` 없이 주입되고, 테스트에서는 Spring 없이 생성자로 객체 생성
> - 실행 환경별 차이는 프로파일(`import`, `postgres`)과 속성 파일로 분리
>
> | 항목 | 이 모듈 | 비교 기준 |
> | --- | --- | --- |
> | 생성자 주입 클래스 | 5개 | main 코드의 `@Autowired` 0회 |
> | `@ConfigurationProperties` 속성 | 3개 (`solvelog.import.*`) | 코드 안 파일 경로 문자열 0개 |
> | 프로파일 | 2개 (`import`, `postgres`) | 기본 프로파일: H2, 가져오기 미실행 |
> | 테스트 Bean 교체 | `Clock` 1개 (`@Primary`) | 운영 코드 변경 0줄 |
>
> **다음 작업**: 그림 오른쪽에서 `SolveController`가 생성되기 전에 생성되어야 하는 Bean 3개를 화살표를 따라 확인하십시오.

![Bean 정의 등록과 생성자 주입 관계](../images/02-bean-graph.svg)

## 1. Bean 정의 출처: 5종

**1-1. 컨텍스트는 시작 시 Bean 정의를 모두 등록한 뒤 의존 대상부터 객체를 생성합니다.** Bean은 컨텍스트가 생성하고 관리하는 객체입니다. 이 모듈의 Bean 정의 출처는 아래 5종입니다.

| 출처 | 선언 방법 | 이 모듈의 Bean |
| --- | --- | --- |
| 컴포넌트 스캔 | `@RestController`, `@Service`, `@Component`, `@Configuration` | `SolveController`, `StatsController`, `SolveService`, `ApiExceptionHandler`, `AcceptedImporter`, `ImportRunner`, `ClockConfig` |
| `@Bean` 메서드 | `@Configuration` 클래스의 메서드 반환값 | `Clock` |
| 속성 클래스 스캔 | `@ConfigurationPropertiesScan` | `ImportProperties` |
| Spring Data JPA | `JpaRepository` 상속 인터페이스 | `SolveRepository` 구현 객체 |
| 자동 구성 | 의존성과 속성에 따라 Spring Boot가 등록 | `JsonMapper`, `DataSource`, `EntityManagerFactory` |

**1-2. 컴포넌트 스캔 범위는 `@SpringBootApplication` 클래스의 패키지와 하위 패키지입니다.** [`SolvelogApplication.kt`](../src/main/kotlin/solvelog/SolvelogApplication.kt)가 `solvelog` 패키지에 있으므로 `solvelog.solve`, `solvelog.importer`도 스캔 대상입니다. [`QuizAnswersTest.kt`](../src/test/kotlin/QuizAnswersTest.kt)의 예제 클래스는 루트 패키지에 선언하여 스캔 대상에서 제외했습니다. 이 파일의 `ObjectConfig`는 final `@Configuration`이므로 스캔되면 모든 테스트 컨텍스트의 시작이 실패합니다.

## 2. 생성자 주입: 주 생성자 1개, @Autowired 생략

**2-1. Kotlin 주 생성자의 매개변수가 주입 대상입니다.** 생성자가 1개이면 Spring은 `@Autowired` 없이 그 생성자를 사용합니다. `private val`로 선언하면 필드 선언과 대입이 생성자 1줄로 끝납니다.

```kotlin
@Service
@Transactional(readOnly = true)
class SolveService(
    private val repository: SolveRepository,
    private val clock: Clock,
) { ... }
```

**2-2. 생성자 주입 클래스는 Spring 없이 테스트할 수 있습니다.** [`SolveServiceTest.kt`](../src/test/kotlin/solvelog/solve/SolveServiceTest.kt)는 컨텍스트를 만들지 않고 목 객체와 고정 시각 `Clock`을 생성자에 직접 전달합니다.

```kotlin
private val repository = mockk<SolveRepository>()
private val service = SolveService(repository, Clock.fixed(now, ZoneOffset.UTC))
```

**2-3. 필드 주입(`@Autowired lateinit var`)은 생성자로 만든 객체에서 의존성이 비어 있습니다.** 주입 전 접근은 `UninitializedPropertyAccessException`입니다. 의존성이 생성자 시그니처에 드러나지 않으므로 테스트 작성자가 누락을 컴파일 시점에 발견할 수 없습니다.

## 3. @Configuration과 @Bean: 직접 생성하는 객체 등록

**3-1. 라이브러리 클래스처럼 어노테이션을 붙일 수 없는 객체는 `@Bean` 메서드로 등록합니다.** [`SolvelogApplication.kt`](../src/main/kotlin/solvelog/SolvelogApplication.kt)의 `ClockConfig`는 `java.time.Clock`을 등록합니다. Bean 이름은 메서드 이름 `clock`입니다.

```kotlin
@Configuration
class ClockConfig {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
```

**3-2. `Clock`을 Bean으로 주입하는 이유는 테스트에서 시각을 고정하기 위해서입니다.** `SolveService`가 `Instant.now()`를 직접 호출하면 테스트마다 `createdAt` 값이 달라집니다. `clock.instant()`를 호출하면 테스트에서 고정 시각 `Clock`으로 교체하여 `createdAt`을 `2027-03-22T00:00:00Z`로 검증할 수 있습니다([`DiTest.kt`](../src/test/kotlin/solvelog/DiTest.kt)).

**3-3. 컨텍스트에 등록된 `ClockConfig` 객체는 CGLIB 하위 클래스입니다.** 클래스 이름은 `solvelog.ClockConfig$$SpringCGLIB$$0` 형식이고 상위 클래스가 `ClockConfig`입니다. 하위 클래스를 만들어야 하므로 [레슨 01](01-project-setup.md)의 `plugin.spring`이 필요합니다.

## 4. @ConfigurationProperties data class: 속성 3개 바인딩

**4-1. 관련 속성 여러 개는 data class 1개로 묶어 주입합니다.** [`AcceptedImporter.kt`](../src/main/kotlin/solvelog/importer/AcceptedImporter.kt)의 `ImportProperties`는 `solvelog.import`로 시작하는 속성 3개를 생성자로 받습니다. 속성 파일의 `default-minutes`는 relaxed binding 규칙으로 `defaultMinutes`에 대응합니다.

```kotlin
@ConfigurationProperties("solvelog.import")
data class ImportProperties(
    val acceptedFile: String,
    val problemsFile: String,
    val defaultMinutes: Int,
)
```

```properties
# src/main/resources/application.properties
solvelog.import.accepted-file=../accepted.txt
solvelog.import.problems-file=../.vitepress/data/problems.json
solvelog.import.default-minutes=40
```

**4-2. 속성 클래스는 `@ConfigurationPropertiesScan`으로 등록합니다.** `SolvelogApplication`에 이 어노테이션이 없으면 `ImportProperties` Bean이 없어 `AcceptedImporter` 생성이 `NoSuchBeanDefinitionException`으로 실패합니다. 개별 등록은 `@EnableConfigurationProperties(ImportProperties::class)`입니다.

**4-3. 명령행 인자는 속성 파일 값보다 우선합니다.** 2026-11-29에 아래 명령으로 `accepted-file`을 테스트 파일로 교체하여 실행했습니다.

```bash
./gradlew :stage-06-spring-boot:bootRun \
  --args='--spring.profiles.active=import --solvelog.import.accepted-file=src/test/resources/import/accepted.txt'
```

**4-4. 파일 경로 속성은 `String` 타입으로 선언했습니다.** 2026-11-29에 `Path` 타입으로 선언하고 `bootRun`을 실행하면 시작이 실패했습니다. 메시지는 `failed to convert java.lang.String to java.nio.file.Path`이고 원인은 `The resource path [/../accepted.txt] has been normalized to [null]`입니다. 내장 Tomcat 실행 시 상대 경로가 ServletContext 리소스로 해석되기 때문입니다. MockMvc 테스트는 내장 Tomcat을 시작하지 않으므로 같은 설정에서 통과했습니다.

## 5. 프로파일: 실행 환경별 Bean과 속성 분리

**5-1. `@Profile`이 붙은 Bean은 해당 프로파일이 활성일 때만 등록됩니다.** `ImportRunner`는 `@Profile("import")`이므로 기본 실행에서는 Bean이 없고 가져오기도 실행되지 않습니다. 기본 컨텍스트에서 `getBean(ImportRunner::class.java)`은 `NoSuchBeanDefinitionException`입니다.

| 프로파일 | 활성화 | 차이 |
| --- | --- | --- |
| 기본 | 인자 없음 | H2 인메모리, 가져오기 미실행 |
| `import` | `--spring.profiles.active=import` | 시작 시 `ImportRunner` 1회 실행 |
| `postgres` | `--spring.profiles.active=postgres` | `application-postgres.properties` 적용, PostgreSQL 연결 |

**5-2. 활성 프로파일은 시작 로그로 확인합니다.** `import` 프로파일 실행 시 `The following 1 profile is active: "import"`가 출력됩니다. 프로파일 여러 개는 쉼표로 지정합니다(`import,postgres`).

## 6. 같은 타입 Bean 2개: @Primary

**6-1. 같은 타입 Bean이 2개이면 주입 대상을 지정해야 합니다.** 지정하지 않으면 컨텍스트 시작이 `NoUniqueBeanDefinitionException`으로 실패합니다. 테스트의 [`FixedClockConfig.kt`](../src/test/kotlin/solvelog/FixedClockConfig.kt)는 `@Primary`로 고정 시각 `Clock`을 우선 주입합니다.

```kotlin
@TestConfiguration
class FixedClockConfig {
    @Bean
    @Primary
    fun fixedClock(): Clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC)
}
```

**6-2. `@TestConfiguration`은 컴포넌트 스캔에서 제외됩니다.** 테스트 클래스가 `@Import(FixedClockConfig::class)`로 지정할 때만 등록되므로 다른 테스트의 `Clock`은 바뀌지 않습니다. `DiTest`의 컨텍스트에는 `clock`, `fixedClock` 2개가 있고 `SolveService`에는 `fixedClock`이 주입됩니다.

## 7. Java Spring과 비교: 생성자, 설정, 속성 클래스

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 생성자 주입 | final 필드, 생성자 작성 (또는 Lombok `@RequiredArgsConstructor`) | 주 생성자 `private val` |
| 설정 클래스 | `@Configuration public class` | `@Configuration class`, `plugin.spring`으로 open |
| 속성 클래스 | record 또는 getter, setter 클래스 | data class |
| 필드 주입 | `@Autowired private X x;` | `@Autowired lateinit var x: X` |

## 8. 퀴즈

**Q1.** 같은 컨텍스트에서 `getBean(SolveService::class.java)`을 2회 호출하면 같은 객체를 반환합니까?

<details><summary>정답</summary>

같은 객체를 반환합니다. Bean의 기본 스코프는 싱글턴이므로 컨텍스트당 객체가 1개입니다.

</details>

**Q2.** 프로파일 없이 시작한 컨텍스트에서 `ImportRunner` 타입 Bean은 몇 개입니까?

<details><summary>정답</summary>

0개입니다. `@Profile("import")`이므로 `import` 프로파일이 활성일 때만 1개가 등록됩니다. `import` 프로파일의 결과는 [`AcceptedImportTest.kt`](../src/test/kotlin/solvelog/importer/AcceptedImportTest.kt)에서 확인합니다.

</details>

**Q3.** `context.getBean(ClockConfig::class.java).javaClass.name`은 `solvelog.ClockConfig`입니까?

<details><summary>정답</summary>

아닙니다. `solvelog.ClockConfig$$SpringCGLIB$$0` 형식의 하위 클래스 이름입니다. `@Configuration` 클래스는 `@Bean` 메서드 호출을 처리하는 CGLIB 하위 클래스로 등록됩니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `@Autowired lateinit var` 필드 주입 | 생성자로 만든 객체에서 접근 시 `UninitializedPropertyAccessException` | 주 생성자 주입 |
| `@ConfigurationPropertiesScan` 누락 | 속성 클래스 Bean 없음, `NoSuchBeanDefinitionException` | 스캔 또는 `@EnableConfigurationProperties` |
| 같은 타입 Bean 2개, 우선순위 미지정 | `NoUniqueBeanDefinitionException` | `@Primary` 또는 `@Qualifier` |
| 프로파일 Bean을 기본 컨텍스트에서 조회 | `NoSuchBeanDefinitionException` | `@ActiveProfiles("import")` 또는 실행 인자 |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| 4-3절 명령에 `--solvelog.import.default-minutes=25` 추가 실행 후 `GET /solves` | 가져온 기록 4건의 `minutes` 25 |
| `application-local.properties`에 `spring.jpa.show-sql=true`를 작성하고 `--spring.profiles.active=local`로 실행 | `POST /solves` 시 콘솔에 `insert into solve` SQL 출력 |
| `ImportProperties`에 `memo: String` 속성을 추가하고 `AcceptedImporter`의 메모 문자열을 대체 | 속성 파일 값이 가져온 기록의 `memo`에 반영 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-06-spring-boot:test --tests "solvelog.DiTest"` 실행 | 2027-03-23 | 학습자 |
| 연습 과제 3개 | 2027-03-24 | 학습자 |
| [레슨 03. REST API](03-rest-api.md) | 2027-03-26 | 학습자 |
