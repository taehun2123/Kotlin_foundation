# 6단계 Kotlin Spring Boot

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 프로젝트 생성, DI, REST API, 예외 처리, JPA 엔티티, 테스트
> - 미니 프로젝트: 2~4단계 풀이 기록을 저장하고 강의별 통계를 반환하는 풀이 기록 API
> - Kotlin 전용 설정 3가지: `plugin.spring`, `plugin.jpa`, `jackson-module-kotlin`
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 17~18주차 (2027-03-22 ~ 04-04) | 20주 중 2주 |
> | 학습 시간 | 40시간 | 레슨 7개 |
> | Spring Boot | 4.2.0 | 2026-11-27 start.spring.io 기본값 |
> | JDK | 21 | start.spring.io 선택지 17, 21, 25, 27 |
> | 상태 | 목차, 그림, API 스펙 작성 | 레슨 문서는 17주차 시작 전 작성 |
>
> **다음 작업**: 17주차 시작 시 start.spring.io의 기본 버전을 다시 확인한 뒤 프로젝트를 생성하십시오.

![요청 처리 계층과 Kotlin 전용 설정](images/spring-layers.svg)

## 1. 레슨 목록: 7개, 40시간

| 번호 | 레슨 | 시간 | 핵심 내용 |
| --- | --- | --- | --- |
| 01 | 프로젝트 생성 | 4시간 | start.spring.io, Gradle Kotlin DSL, 생성된 빌드 파일의 Kotlin 플러그인 3종 |
| 02 | DI와 Bean | 5시간 | 주 생성자 주입, `@Configuration`, `@ConfigurationProperties` data class, 프로파일 |
| 03 | REST API | 6시간 | `@RestController`, 요청, 응답 DTO data class, 검증 어노테이션 적용 대상 |
| 04 | 예외 처리 | 5시간 | `@RestControllerAdvice`, `ProblemDetail`, 오류 응답 형식 |
| 05 | JPA와 Kotlin 엔티티 | 8시간 | 엔티티에 data class를 쓰지 않는 이유, id 타입, 지연 로딩과 `allOpen` 설정 |
| 06 | 테스트 | 6시간 | JUnit Jupiter, MockK, Controller 테스트, Repository 테스트 |
| 07 | 미니 프로젝트 완성 | 6시간 | 2절 API 구현, 2~4단계 풀이 기록 입력 |

## 2. 미니 프로젝트: 풀이 기록 API

**2-1. 2~4단계 레슨 문서의 풀이 기록 표를 저장하고 조회하는 API입니다.** 알고리즘 단계에서 만든 데이터를 사용하므로 테스트 데이터를 별도로 만들 필요가 없습니다.

| 메서드 | 경로 | 기능 | 응답 |
| --- | --- | --- | --- |
| POST | `/solves` | 풀이 기록 등록 | 201, 생성된 기록 |
| GET | `/solves?lecture=0x09` | 강의별 목록 | 200, 기록 목록 |
| GET | `/solves/{id}` | 단건 조회 | 200, 없으면 404 |
| PATCH | `/solves/{id}` | 결과, 메모 수정 | 200 |
| DELETE | `/solves/{id}` | 삭제 | 204 |
| GET | `/stats/lectures` | 강의별 풀이 수, 평균 소요 시간 | 200 |

| 필드 | 타입 | 검증 |
| --- | --- | --- |
| `problemId` | Int | 1000 이상 |
| `lecture` | String | `0x00`~`0x1F`, `A`~`E` |
| `category` | String | 연습, 필수, 권장, 응용 중 하나 |
| `result` | String | 정답, 오답, 시간 초과 중 하나 |
| `minutes` | Int | 1 이상 |
| `memo` | String? | 1,000자 이하 |

## 3. Kotlin 엔티티 설계 기준

**3-1. JPA 엔티티는 data class 대신 일반 class로 선언합니다.** data class의 equals, hashCode는 모든 주 생성자 프로퍼티를 사용합니다. 지연 로딩 연관 관계가 포함되면 비교 시점에 추가 쿼리가 발생하고, id가 null인 저장 전 객체끼리 같다고 판단합니다.

**3-2. 지연 로딩 프록시를 위해 엔티티도 open이어야 합니다.** `kotlin("plugin.spring")`은 Spring 어노테이션만 대상으로 하므로 `@Entity` 클래스는 `allOpen` 설정에 별도로 추가합니다. 레슨 05에서 설정 전후의 프록시 생성 여부를 테스트로 확인합니다.

## 4. 완료 조건

- [ ] 레슨 7개 문서 작성
- [ ] 2절 API 6개 구현, Controller 테스트와 Repository 테스트 통과
- [ ] 2~4단계 기본 문제 풀이 기록 입력 후 `/stats/lectures` 결과 확인
- [ ] 3절 설계 기준을 테스트로 검증

## 5. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~04, 등록, 조회 API | 2027-03-28 | 학습자 |
| 레슨 05~07, JPA, 테스트, 통계 API | 2027-04-04 | 학습자 |
| [7단계 심화](../stage-07-spring-boot-deep/README.md) 측정 기준값 기록 | 2027-04-04 | 학습자 |
