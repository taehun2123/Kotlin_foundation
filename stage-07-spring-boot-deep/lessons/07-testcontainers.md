# 레슨 07. Testcontainers 통합 테스트

> **요약** (기준일 2026-11-29)
>
> - PostgreSQL 17, Redis 7 컨테이너를 `@Bean @ServiceConnection`으로 등록합니다. Spring Boot가 컨테이너 주소, 포트, 계정으로 연결 정보를 대체하므로 속성 파일 수정이 필요 없습니다.
> - `@Testcontainers(disabledWithoutDocker = true)`로 Docker가 없는 환경에서는 클래스 전체를 건너뜁니다. 2026-11-29 로컬 실행(Docker 미실행)에서 7개를 건너뛰었습니다.
> - H2와 PostgreSQL에서 같은 JPQL을 실행해 null 정렬 위치, 대소문자 정렬, 오류 메시지를 비교합니다. H2 값은 로컬 실행 결과이고, PostgreSQL 값은 CI 실행으로 확인할 단정문입니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 라이브러리 | Testcontainers 2.0.5, `spring-boot-testcontainers` 4.2.0 | Spring Boot 4.2.0 BOM 관리 버전 |
> | 컨테이너 테스트 | `PostgresIntegrationTest` 5개, `RedisCacheIntegrationTest` 2개 | 로컬 7개 건너뜀 |
> | H2 비교 테스트 | `H2DatabaseTest` 4개, 퀴즈 검증 2개 | 2026-11-29 통과 |
> | PostgreSQL 결과 | 미측정 (로컬 Docker 미실행) | CI(GitHub Actions, ubuntu)에서 실행 대상 |
>
> **다음 작업**: 그림 아래 표의 5개 항목 중 두 DB 결과가 같은 항목 2개를 고르십시오.

![Testcontainers 통합 테스트 실행 경로](../images/07-testcontainers.svg)

## 1. 컨테이너 Bean: @ServiceConnection

**1-1. [`ContainerConfigs.kt`](../src/test/kotlin/solvelog/integration/ContainerConfigs.kt)는 컨테이너를 `@TestConfiguration`의 Bean으로 선언합니다.** 컨테이너 Bean은 Spring 컨텍스트 시작 시 실행되고 컨텍스트 종료 시 중지됩니다. 테스트 클래스는 `@Import(PostgresContainerConfig::class)`로 사용합니다.

```kotlin
@TestConfiguration(proxyBeanMethods = false)
class PostgresContainerConfig {
    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:17")
}
```

**1-2. `@ServiceConnection`은 컨테이너 정보로 `spring.datasource.url`, 계정, 비밀번호를 대체합니다.** `PostgreSQLContainer`는 클래스 종류로 JDBC 연결임을 판별합니다. Redis는 범용 `GenericContainer`이므로 `@ServiceConnection(name = "redis")`로 연결 종류를 지정합니다.

**1-3. Testcontainers 2.0에서 PostgreSQL 모듈의 artifact와 패키지 이름이 바뀌었습니다.** artifact는 `org.testcontainers:testcontainers-postgresql`, 클래스는 `org.testcontainers.postgresql.PostgreSQLContainer`이고 타입 매개변수가 없습니다. 이전 패키지 `org.testcontainers.containers.PostgreSQLContainer`도 jar에 남아 있습니다(2026-11-29 jar 목록 확인).

## 2. Docker 없는 환경: 건너뛰기와 CI 실행

**2-1. `disabledWithoutDocker = true`는 Docker 연결 실패 시 클래스를 비활성화합니다.** 로컬 `./gradlew test`는 통과하고 JUnit 보고서에 건너뜀으로 기록됩니다. 비활성화된 클래스는 Spring 컨텍스트를 만들지 않습니다.

| 환경 | Docker | 결과 |
| --- | --- | --- |
| 로컬 macOS (2026-11-29) | colima 미실행 | 7개 건너뜀, 실패 0 |
| GitHub Actions `ubuntu-latest` | 사용 가능 | 컨테이너 시작 후 실행 (`.github/workflows/test.yml`) |

**2-2. 로컬에서 컨테이너 테스트를 실행하려면 Docker를 먼저 시작하십시오.** colima 사용 시 `colima start` 후 아래 명령을 실행하십시오.

```bash
./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.integration.*"
```

## 3. 스키마 생성: ddl-auto 기본값

**3-1. Spring Boot의 `spring.jpa.hibernate.ddl-auto` 기본값은 내장 DB 판정 결과로 정해집니다.** 메모리 H2는 `create-drop`, 그 외는 `none`입니다. `EmbeddedDatabaseConnection.isEmbedded(드라이버, URL)` 결과로 확인했습니다.

| URL | 내장 DB 판정 | ddl-auto 기본값 |
| --- | --- | --- |
| `jdbc:h2:mem:solvelog` | true | `create-drop` (테스트 컨텍스트의 `hibernate.hbm2ddl.auto` 확인) |
| `jdbc:h2:file:./solvelog` | false | `none` |
| `jdbc:postgresql://localhost:5432/solvelog` | false | `none` |

**3-2. `PostgresIntegrationTest`는 `spring.jpa.hibernate.ddl-auto=create-drop`을 지정합니다.** 운영 DB 스키마는 Flyway, Liquibase 같은 마이그레이션 도구로 관리하고, `application-postgres.properties`의 `update`는 학습용 설정입니다.

## 4. 같은 시나리오, 두 DB: 결과 비교

**4-1. [`DatabaseScenarios.kt`](../src/test/kotlin/solvelog/integration/DatabaseScenarios.kt)는 두 DB에서 같은 JPQL을 실행하는 함수 3개입니다.** [`H2DatabaseTest.kt`](../src/test/kotlin/solvelog/integration/H2DatabaseTest.kt)와 [`PostgresIntegrationTest.kt`](../src/test/kotlin/solvelog/integration/PostgresIntegrationTest.kt)가 같은 함수를 호출하고 DB별 기대값을 단정합니다.

| 시나리오 | 입력 | JPQL |
| --- | --- | --- |
| `memoOrder` | memo `b`, null, `a` | `select s.memo from Solve s order by s.memo` |
| `languageOrder` | language `kotlin`, `Java`, `Kotlin`, `java` | `select s.language from Solve s order by s.language` |
| `roundedAverage` | minutes 10, 20, 40 | `select round(avg(s.minutes), 1) from Solve s` |

**4-2. `round(x, 1)`은 Hibernate가 DB별 SQL로 변환합니다.** PostgreSQL의 `round` 함수는 `numeric` 인자만 소수 자릿수를 받으므로, Hibernate 7.4.15의 `PostgreSQLTruncRoundFunction`이 `cast(... as numeric)`을 포함한 식으로 변환합니다(2026-11-29 hibernate-core jar의 클래스 상수 확인).

**4-3. PostgreSQL 정렬 결과는 데이터베이스 정렬 규칙(collation)에 따라 달라집니다.** `postgres:17` 이미지는 Debian 기반이고 기본 정렬 규칙은 `en_US.utf8`입니다. `PostgresIntegrationTest`의 대소문자 정렬 단정값은 이 정렬 규칙 기준이고 로컬에서는 실행하지 않았습니다.

## 5. 측정 비교: H2와 PostgreSQL 결과 차이

**5-1. H2 열은 2026-11-29 로컬 실행 결과입니다.** PostgreSQL 열은 Docker 미실행으로 측정하지 못했습니다. CI 실행 후 `build/test-results/test/TEST-solvelog.integration.PostgresIntegrationTest.xml`의 통과 여부로 기록하십시오.

| 항목 | 변경 전 (H2 2.5.252) | 변경 후 (PostgreSQL 17) | 측정 조건 |
| --- | --- | --- | --- |
| `order by memo` 결과 | `[null, a, b]` | 미측정 | 오름차순, null 1건 |
| `order by language` 결과 | `[Java, Kotlin, java, kotlin]` | 미측정 | 대소문자 혼합 4건 |
| `round(avg(minutes), 1)` | 23.3 | 미측정 | 10, 20, 40분 |
| 길이 초과 예외 종류 | `DataIntegrityViolationException` | 미측정 | `language` 256자 |
| 길이 초과 메시지 | `Value too long for column "LANGUAGE CHARACTER VARYING(255)"` | 미측정 | 같은 조건 |
| `GET /solves`, `/solves/search` 쿼리 수 | 1회, 3회 | 미측정 | 기록 352건 |
| 컨테이너 시작 시간 | 해당 없음 | 미측정 | 측정 절차 5-3절 |

**5-2. `PostgresIntegrationTest`의 단정값은 아래와 같습니다.** 공식 문서와 이미지 설정 기준으로 작성한 기대값이고 CI 실행으로 확인합니다.

| 항목 | 단정값 |
| --- | --- |
| `order by memo` | `[a, b, null]` (PostgreSQL 오름차순 기본값 NULLS LAST) |
| `order by language` | `[java, Java, kotlin, Kotlin]` (`en_US.utf8`) |
| `round(avg(minutes), 1)` | 23.3 |
| 길이 초과 | `DataIntegrityViolationException`, 메시지에 `value too long for type character varying(255)` |
| 쿼리 수 | `GET /solves` 1회, `GET /solves/search?category=필수` 3회 |

**5-3. 컨테이너 시작 시간은 Docker 실행 환경에서 아래 순서로 측정하십시오.**

1. `docker pull postgres:17`로 이미지를 미리 받으십시오. 첫 실행의 이미지 다운로드 시간을 제외합니다.
2. `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.integration.PostgresIntegrationTest" -i`를 실행하십시오.
3. 로그의 `Container postgres:17 started in PT...S` 값을 3회 기록하십시오.

## 6. Java Spring과 비교: 컨테이너 선언

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 정적 컨테이너 필드 | `@Container static PostgreSQLContainer<?> postgres` | `companion object { @Container @JvmStatic val postgres }` |
| Bean 방식 | `@Bean @ServiceConnection PostgreSQLContainer postgres()` | 같은 방식, 반환 타입 추론 |
| 범용 컨테이너 타입 | `GenericContainer<?>` | `GenericContainer<*>` |
| Docker 없을 때 건너뛰기 | `@Testcontainers(disabledWithoutDocker = true)` | 같음 |

## 7. 퀴즈

**Q1.** H2에서 memo `b`, null, `a`를 저장하고 `order by s.memo`로 조회하면 결과 순서는 무엇입니까?

<details><summary>정답</summary>

`[null, a, b]`입니다. H2는 오름차순에서 null을 처음에 배치합니다. PostgreSQL 단정값은 `[a, b, null]`입니다.

</details>

**Q2.** H2에서 language `kotlin`, `Java`, `Kotlin`, `java`를 `order by s.language`로 조회하면 결과 순서는 무엇입니까?

<details><summary>정답</summary>

`[Java, Kotlin, java, kotlin]`입니다. 대문자 코드 값이 소문자보다 작으므로 대문자 2개가 먼저 나옵니다.

</details>

**Q3.** `language` 컬럼(`varchar(255)`)에 256자를 저장하면 H2에서 발생하는 예외 종류는 무엇입니까?

<details><summary>정답</summary>

`DataIntegrityViolationException`입니다. Spring이 DB별 SQL 오류를 같은 예외 종류로 변환합니다. 메시지 문자열은 DB마다 다릅니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 컨테이너 DB 테스트에 `ddl-auto` 미지정 | 내장 DB가 아니므로 기본값 `none`, 테이블 미생성 | `spring.jpa.hibernate.ddl-auto=create-drop` 또는 마이그레이션 도구 |
| H2 정렬 결과를 운영 DB 결과로 가정 | null, 대소문자 정렬 위치 차이 | 운영 DB 컨테이너 테스트, `nulls last` 명시 |
| 오류 메시지 문자열로 예외 판정 | DB 교체 시 판정 실패 | 예외 종류(`DataIntegrityViolationException`)로 판정 |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `memoOrder`의 JPQL을 `order by s.memo nulls last`로 변경 | H2, PostgreSQL 모두 `[a, b, null]` |
| Docker 실행 후 5-3절 절차로 컨테이너 시작 시간 측정 | 5절 표의 미측정 칸 기록 |
| `PostgresIntegrationTest`에 레슨 03 조건 조합 16가지 검증 추가 | PostgreSQL에서 16개 통과 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.integration.*"` 실행, 건너뜀 또는 통과 확인 | 2027-04-15 | 학습자 |
| CI 실행 결과로 5절 표의 PostgreSQL 열 기록 | 2027-04-16 | 학습자 |
| [레슨 08. 관측과 배포](08-observability-deploy.md) | 2027-04-16 | 학습자 |
