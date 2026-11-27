# 5단계 Java와 Kotlin

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 문법 대응, null과 플랫폼 타입, 상호 호출, 바이트코드, 컬렉션 변성, Spring 관련 차이
> - 실습 방식: Java와 Kotlin 소스를 한 Gradle 모듈에 두고 서로 호출하는 테스트 작성
> - 6단계 준비: final 기본값, 기본 생성자, null 표시 방식이 Spring 설정에 주는 영향 확인
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 14주차 (2027-03-01 ~ 03-07) | 18주 중 1주 |
> | 학습 시간 | 20시간 | 레슨 6개 |
> | 변환 실습 | 2~4단계 풀이 3개를 Java로 변환 | 줄 수, 채점 시간 비교 |
> | 상태 | 목차, 그림 작성 | 레슨 문서는 14주차 시작 전 작성 |
>
> **다음 작업**: 1단계 레슨마다 있는 "Java 비교" 표를 먼저 다시 읽으십시오.

![같은 값 객체의 Java와 Kotlin 비교](images/java-vs-kotlin.svg)

## 1. 레슨 목록: 6개, 20시간

| 번호 | 레슨 | 시간 | 핵심 내용 | 실습 결과물 |
| --- | --- | --- | --- | --- |
| 01 | 문법 대응표 | 3시간 | 변수, 함수, 클래스, 제어문, 예외 | 대응표 문서 |
| 02 | null과 플랫폼 타입 | 3시간 | `String!`, `@Nullable`, JSpecify 어노테이션 | Java 메서드 반환값 처리 테스트 |
| 03 | 상호 호출 | 4시간 | `@JvmStatic`, `@JvmOverloads`, `@JvmField`, `@Throws`, SAM 변환 | Java에서 Kotlin 호출 예제 |
| 04 | 바이트코드 비교 | 3시간 | 프로퍼티, 최상위 함수, 확장 함수, data class의 컴파일 결과 | `javap -c` 출력 비교표 |
| 05 | 컬렉션과 제네릭 변성 | 3시간 | 읽기 전용 List와 `java.util.List`, `out`, `in`, `reified` | 변성 오류 재현 테스트 |
| 06 | Spring 관련 차이, 변환 실습 | 4시간 | final과 프록시, 기본 생성자, Jackson, 풀이 3개 변환 | Java 풀이 3개, 비교표 |

## 2. 클래스 선언 비교: Java 클래스, record, data class

**2-1. 그림의 값 객체를 기능별로 비교하면 아래와 같습니다.**

| 기능 | Java 클래스 | Java record (16 이상) | Kotlin data class |
| --- | --- | --- | --- |
| 선언 줄 수 (그림 기준) | 30줄 | 1줄 | 4줄 (1문장) |
| equals, hashCode, toString | 직접 작성 | 자동 생성 | 자동 생성 |
| copy | 직접 작성 | 없음 | 자동 생성 |
| 구조 분해 | 없음 | 레코드 패턴 (Java 21) | `val (name, age) = user` |
| 가변 프로퍼티 | 가능 | 불가 | `var`로 가능 |
| 상속 | 가능 | 불가 | 불가 (data class는 open 불가) |
| null 표시 | 어노테이션 | 어노테이션 | 타입 (`String?`) |

## 3. 6단계와 연결되는 차이 3가지

**3-1. Kotlin 클래스는 기본 final이고 Spring 프록시는 상속으로 생성됩니다.** `kotlin("plugin.spring")`이 Spring 어노테이션 클래스를 open으로 컴파일합니다.

**3-2. JPA는 인자 없는 생성자로 엔티티를 생성합니다.** Kotlin 주 생성자만 있는 클래스에는 인자 없는 생성자가 없으므로 `kotlin("plugin.jpa")`가 생성합니다.

**3-3. Kotlin은 checked exception이 없습니다.** Java 메서드가 `IOException`을 던져도 Kotlin 호출부에서 `try` 없이 컴파일됩니다. Spring `@Transactional`은 기본 설정에서 RuntimeException만 롤백하므로 7단계 레슨 01에서 롤백 규칙을 확인합니다.

## 4. 실습 모듈 구성

**4-1. 14주차 시작 시 `stage-05-java-vs-kotlin` Gradle 모듈을 추가합니다.** Kotlin JVM 플러그인은 `src/main/java`와 `src/main/kotlin`을 함께 컴파일하므로 별도 설정 없이 상호 호출을 테스트할 수 있습니다.

```text
stage-05-java-vs-kotlin/
├── src/main/java/interop/      # Java 코드
├── src/main/kotlin/interop/    # Kotlin 코드
└── src/test/kotlin/interop/    # 상호 호출 테스트
```

## 5. 완료 조건

- [ ] 레슨 6개 문서 작성
- [ ] Java에서 Kotlin, Kotlin에서 Java 호출 테스트 각 3개 이상 통과
- [ ] `javap -c` 비교표 4종 작성 (프로퍼티, 최상위 함수, 확장 함수, data class)
- [ ] 알고리즘 풀이 3개 Java 변환, 줄 수와 채점 시간 비교표 작성

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~03 | 2027-03-04 | 학습자 |
| 레슨 04~06, 변환 실습 | 2027-03-07 | 학습자 |
| [6단계 Spring Boot](../stage-06-spring-boot/README.md) 프로젝트 생성 | 2027-03-08 | 학습자 |
