# 6단계 Kotlin Spring Boot

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 프로젝트 생성, DI, REST API, 예외 처리, JPA 엔티티, 테스트
> - 미니 프로젝트: 2~4단계 풀이 기록을 저장하고 강의별 통계를 반환하는 풀이 기록 API (`solvelog` 패키지)
> - Kotlin 전용 설정 3가지: `plugin.spring`, `plugin.jpa`, `jackson-module-kotlin`
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 17~18주차 (2027-03-22 ~ 04-04) | 20주 중 2주 |
> | 학습 시간 | 40시간 | 레슨 7개 |
> | Spring Boot | 4.2.0 | 2026-11-29 start.spring.io 기본값 |
> | JDK | 17 이상 (툴체인 미지정) | 로컬 17, CI 21에서 빌드 |
> | 상태 | 레슨 7개, 그림 8개, 테스트 51개 통과 | 레슨 동작 31개, 퀴즈 검증 20개 |
>
> **다음 작업**: [레슨 01](lessons/01-project-setup.md)을 읽고 `./gradlew :stage-06-spring-boot:test`를 실행하십시오.

![요청 처리 계층과 Kotlin 전용 설정](images/spring-layers.svg)

## 1. 레슨 목록: 7개, 40시간

| 번호 | 레슨 | 시간 | 핵심 내용 | 주요 테스트 |
| --- | --- | --- | --- | --- |
| 01 | [프로젝트 생성](lessons/01-project-setup.md) | 4시간 | start.spring.io, Gradle Kotlin DSL, 생성된 빌드 파일의 Kotlin 설정 3종 | `QuizAnswersTest` |
| 02 | [DI와 Bean](lessons/02-di-and-beans.md) | 5시간 | 주 생성자 주입, `@Configuration`, `@ConfigurationProperties` data class, 프로파일 | `DiTest` 5 |
| 03 | [REST API](lessons/03-rest-api.md) | 6시간 | `@RestController`, 요청, 응답 DTO data class, 검증 어노테이션 적용 대상 | `SolveControllerTest` 9 |
| 04 | [예외 처리](lessons/04-exception-handling.md) | 5시간 | `@RestControllerAdvice`, `ProblemDetail`, 오류 응답 형식 | `SolveControllerTest` 9 |
| 05 | [JPA와 Kotlin 엔티티](lessons/05-jpa-entities.md) | 8시간 | 엔티티에 data class를 쓰지 않는 이유, id 타입, 지연 로딩 프록시, 변경 감지 | `SolveRepositoryTest` 4, `EntityDesignTest` 5 |
| 06 | [테스트](lessons/06-testing.md) | 6시간 | JUnit Jupiter, MockK, Controller 테스트, Repository 테스트, 컨텍스트 캐시 | `SolveServiceTest` 4 |
| 07 | [풀이 기록 API 완성](lessons/07-mini-project.md) | 6시간 | 2절 API 실행 확인, 2~4단계 풀이 기록 가져오기 | `SolveApiTest` 2, `AcceptedImportTest` 1, `ParseAcceptedTest` 1 |

## 2. 미니 프로젝트: 풀이 기록 API

**2-1. 2~4단계 풀이 기록을 저장하고 조회하는 API입니다.** 알고리즘 단계에서 만든 데이터를 사용하므로 테스트 데이터를 별도로 만들 필요가 없습니다. 실행 방법과 curl 응답은 [레슨 07](lessons/07-mini-project.md)에 있습니다.

| 메서드 | 경로 | 기능 | 응답 |
| --- | --- | --- | --- |
| POST | `/solves` | 풀이 기록 등록 | 201, 생성된 기록 |
| GET | `/solves?lecture=0x09` | 강의별 목록, `lecture` 생략 시 전체 | 200, 기록 목록 (id 순서) |
| GET | `/solves/{id}` | 단건 조회 | 200, 없으면 404 |
| PATCH | `/solves/{id}` | 결과, 메모 수정 (null 필드는 변경 안 함) | 200, 없으면 404 |
| DELETE | `/solves/{id}` | 삭제 | 204, 없으면 404 |
| GET | `/stats/lectures` | 강의별 풀이 수, 평균 소요 시간 (소수 첫째 자리) | 200 |

| 필드 | 타입 | 검증 |
| --- | --- | --- |
| `problemId` | Int | 1000 이상 |
| `lecture` | String | `0x00`~`0x1F`, `A`~`E` |
| `category` | String | 연습, 필수, 권장, 응용 중 하나 |
| `result` | String | 정답, 오답, 시간 초과 중 하나 |
| `minutes` | Int | 1 이상 |
| `memo` | String? | 1,000자 이하 |
| `language` | String | 1~20자, 생략 시 `C++17` (1단계 풀이는 `Kotlin` 지정) |

**2-2. 응답 필드는 요청 필드 7개와 `id`, `createdAt`(UTC ISO-8601)입니다.** 오류 응답은 RFC 9457 `ProblemDetail`(`application/problem+json`)이고 검증 실패 시 `errors` 필드에 필드별 메시지를 포함합니다([레슨 04](lessons/04-exception-handling.md)).

**2-3. 2~4단계 풀이 기록은 `import` 프로파일의 가져오기 기능으로 입력합니다.** 저장소 루트의 `accepted.txt` 번호와 `.vitepress/data/problems.json`의 강의, 분류 정보로 정답 기록을 생성합니다. 같은 번호, 강의의 정답 기록이 있으면 건너뜁니다.

## 3. Kotlin 엔티티 설계 기준

**3-1. JPA 엔티티는 data class 대신 일반 class로 선언합니다.** data class의 equals, hashCode는 모든 주 생성자 프로퍼티를 사용합니다. id가 null인 저장 전 객체끼리 같다고 판단하고, id 할당 후 hashCode가 바뀌어 HashSet 조회에 실패합니다. [`EntityDesignTest.kt`](src/test/kotlin/solvelog/solve/EntityDesignTest.kt)가 두 동작을 비교합니다.

**3-2. 지연 로딩 프록시를 위해 엔티티도 open이어야 합니다.** `kotlin("plugin.spring")`은 Spring 어노테이션만 대상으로 합니다. Kotlin 2.4.21의 `kotlin("plugin.jpa")`는 인자 없는 생성자와 함께 `@Entity`, `@Embeddable`, `@MappedSuperclass` 클래스의 open 처리(`allOpen` jpa 프리셋)를 적용하므로 `allOpen` 블록을 별도로 추가하지 않습니다. 2026-11-29 확인 결과는 아래와 같습니다([레슨 05](lessons/05-jpa-entities.md) 3절).

| 설정 | `Solve` 수정자 | `getReference` 반환 |
| --- | --- | --- |
| `plugin.jpa` (현재) | `public class` | `Solve$HibernateProxy`, 초기화 전 |
| `plugin.noarg`만 적용 | `public final class` | `Solve`, 즉시 SELECT |

## 4. 모듈 구성과 실행: 버전, 명령, 테스트

**4-1. 사용 버전은 2026-11-29 `./gradlew :stage-06-spring-boot:dependencies` 결과입니다.**

| 항목 | 버전 |
| --- | --- |
| Spring Boot, Spring Boot Gradle 플러그인 | 4.2.0 |
| Spring Framework | 7.1.0 |
| Kotlin (플러그인, `kotlin-stdlib`) | 2.4.21 |
| `io.spring.dependency-management` | 1.1.7 |
| Hibernate ORM, Hibernate Validator | 7.4.15.Final, 9.1.6.Final |
| Jackson (`tools.jackson`) | 3.1.8 |
| H2, PostgreSQL JDBC | 2.5.252, 42.7.14 |
| JUnit, MockK | 6.1.3, 1.14.12 |

**4-2. 실행과 테스트 명령은 아래와 같습니다.**

| 목적 | 명령 |
| --- | --- |
| 모듈 테스트 | `./gradlew :stage-06-spring-boot:test` |
| 서버 실행 (H2, 8080 포트) | `./gradlew :stage-06-spring-boot:bootRun` |
| 서버 실행, 풀이 기록 가져오기 | `./gradlew :stage-06-spring-boot:bootRun --args='--spring.profiles.active=import'` |

**4-3. 테스트 51개는 아래와 같이 구성합니다.** 종류별 생성 범위는 [레슨 06](lessons/06-testing.md)에 있습니다.

| 종류 | 위치 | 테스트 수 |
| --- | --- | --- |
| 단위 (MockK) | `src/test/kotlin/solvelog/solve/SolveServiceTest.kt`, `importer/AcceptedImportTest.kt`의 `ParseAcceptedTest` | 5 |
| `@WebMvcTest` | `SolveControllerTest.kt` | 9 |
| `@DataJpaTest` | `SolveRepositoryTest.kt`, `EntityDesignTest.kt` | 9 |
| `@SpringBootTest` | `DiTest.kt`, `SolveApiTest.kt`, `AcceptedImportTest.kt` | 8 |
| 퀴즈 검증 | `src/test/kotlin/QuizAnswersTest.kt` (클래스 3개) | 20 |

## 5. 완료 조건

- [x] 레슨 7개 문서 작성
- [x] 2절 API 6개 구현, Controller 테스트와 Repository 테스트 통과
- [ ] 2~4단계 기본 문제 풀이 기록 입력 후 `/stats/lectures` 결과 확인
- [x] 3절 설계 기준을 테스트로 검증

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~04, 등록, 조회 API | 2027-03-28 | 학습자 |
| 레슨 05~07, JPA, 테스트, 통계 API | 2027-04-04 | 학습자 |
| 2~4단계 풀이 기록 가져오기, `/stats/lectures` 결과 저장 | 2027-04-04 | 학습자 |
| [7단계 심화](../stage-07-spring-boot-deep/README.md) 측정 기준값 기록 | 2027-04-04 | 학습자 |
