# 5단계 C++과 Kotlin

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 문법 대응, 메모리 모델과 객체 수명, STL과 Kotlin 컬렉션, 네이티브 실행과 JVM 실행, 같은 알고리즘 성능 측정, JVM과 Spring 준비
> - 실습 방식: 같은 기능을 C++과 Kotlin으로 작성하고 같은 항목을 두 언어 테스트로 검사, 실행 시간과 메모리는 `benchmark` 태스크로 측정
> - 측정 결과: Kotlin(JVM)의 hello 시작 시간과 최대 RSS는 C++의 7.4배, 21.3배이고, 알고리즘 3개의 실행 시간은 C++ `scanf` 버전의 0.7~2.9배
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 16주차 (2027-03-15 ~ 03-21) | 20주 중 1주 |
> | 학습 시간 | 20시간 | 레슨 6개 |
> | 그림 | 7개 | 레슨 그림 6개, 단계 요약 그림 1개 |
> | 테스트 | 82개 (채점 케이스 31, C++ 단위 테스트 6, Kotlin 테스트 45) | 퀴즈 검증 C++ 1, Kotlin 4 포함 |
> | 상태 | 레슨 6개, 테스트 82개 통과 | 2026-11-29 작성 |
>
> **다음 작업**: [레슨 01](lessons/01-syntax-map.md)을 읽고 `./gradlew :stage-05-cpp-vs-kotlin:test`를 실행하십시오.

![같은 구간 합 코드의 C++과 Kotlin 비교, 측정값 요약](images/cpp-vs-kotlin.svg)

## 1. 레슨 목록: 6개, 20시간

**1-1. 레슨 번호 순서대로 진행합니다.** 각 레슨은 그림, 개념 설명, C++과 Kotlin 코드 비교, 예제 코드와 테스트, 퀴즈, 흔한 실수, 연습 과제로 구성합니다.

| 번호 | 레슨 | 시간 | 핵심 내용 | 예제 코드 | 테스트 |
| --- | --- | --- | --- | --- | --- |
| 01 | [C++과 Kotlin 문법 대응표](lessons/01-syntax-map.md) | 3시간 | 변수, 함수, 클래스, 제어문, 람다, 예외, 템플릿과 제네릭, 문자열 | `lesson01/syntax.hpp`, `lesson01/Syntax.kt` | `syntax_test.cpp`, `SyntaxTest` 7개 |
| 02 | [메모리 모델과 객체 수명](lessons/02-memory-model.md) | 4시간 | 스택과 힙, 값과 참조, 복사와 이동, RAII와 GC, 댕글링 참조 | `lesson02/memory.hpp`, `lesson02/Memory.kt` | `memory_test.cpp`, `MemoryTest` 5개 |
| 03 | [STL과 Kotlin 컬렉션](lessons/03-stl-vs-collections.md) | 3시간 | `vector`, `map`, `priority_queue` 대응, 반복자, 컬렉션 함수, 박싱 비용 | `lesson03/containers.hpp`, `lesson03/Collections.kt` | `containers_test.cpp`, `CollectionsTest` 8개 |
| 04 | [네이티브 실행과 JVM 실행](lessons/04-compile-and-runtime.md) | 3시간 | 컴파일 결과, JIT와 예열, 시작 시간, 최대 RSS | `lesson04/hello.cpp`, `sum_to.cpp`, `Hello.kt`, `SumTo.kt` | `binary_test.cpp`, `RuntimeTest` 3개, 채점 1개 |
| 05 | [같은 알고리즘 성능 비교 실습](lessons/05-performance-lab.md) | 4시간 | 알고리즘 3개, 출력 일치, 실행 시간, 메모리, 줄 수 | `lab/` C++ 6개, Kotlin 5개 | 채점 30개, `LabTest` 3개 |
| 06 | [JVM과 Spring 준비](lessons/06-jvm-and-spring.md) | 3시간 | Java 호출, final과 프록시, 인자 없는 생성자, 플랫폼 타입, JSpecify | `lesson06/` Java 5개, Kotlin 3개, C++ 1개 | `classes_test.cpp`, `NullTest` 6개, `SpringPluginTest` 5개, `InteropTest` 4개 |

## 2. 측정 결과 요약: 시작 시간, 실행 시간, 메모리

**2-1. 아래 값은 Apple M4 Pro, macOS 27.2.1, Apple clang 21.0.0, Temurin 17.0.14에서 `benchmark` 태스크를 3회 실행한 중앙값입니다.** 측정 구간과 조건은 [레슨 05의 3절, 5절](lessons/05-performance-lab.md#5-측정-조건-기기-os-컴파일러-jdk-입력-반복)에 있습니다.

| 측정 | C++ | Kotlin | 상세 |
| --- | --- | --- | --- |
| hello 시작 시간 | 3.0 ms | 22.2 ms | 레슨 04 3절 |
| hello 최대 RSS | 1.9 MB | 40.5 MB | 레슨 04 4절 |
| 같은 JVM 반복 실행 (gridbfs) | 해당 없음 | 1회차 152.5 ms, 30회차 109.1 ms | 레슨 04 2절 |
| prefixsum 실행 시간 | `cin` 2,233.6 ms, `scanf` 176.5 ms | 프로세스 201.7 ms, 예열 후 120.2 ms | 레슨 05 4절 |
| gridbfs 실행 시간 | `cin` 234.5 ms, `scanf` 66.9 ms | 프로세스 194.2 ms, 예열 후 126.9 ms | 레슨 05 4절 |
| sortsearch 실행 시간 | `cin` 1,326.3 ms, `scanf` 217.7 ms | 프로세스 263.9 ms, 예열 후 187.3 ms | 레슨 05 4절 |
| 알고리즘 3개 최대 RSS | `scanf` 5.9~22.6 MB | 프로세스 94.8~218.3 MB | 레슨 05 4절 |
| 정수 100만 개 힙 증가량 | 해당 없음 | `IntArray` 4.2 MB, `MutableList<Int>` 20.2 MB | 레슨 03 6절 |

**2-2. macOS libc++ `cin`의 정수 해석 시간은 언어 차이보다 큽니다.** 같은 C++ 알고리즘에서 `cin`을 `scanf`로 바꾸면 3.5~12.7배 빠르고, C++ `scanf` 대비 Kotlin 시간은 0.7~2.9배입니다. Linux g++(libstdc++) 환경은 측정하지 않았습니다.

## 3. 6단계와 연결되는 차이 3가지

**3-1. Kotlin 클래스와 메서드는 기본 final이고 Spring 클래스 프록시는 상속으로 생성됩니다.** C++ 멤버 함수가 `virtual` 없이 재정의되지 않는 것과 같은 방향의 기본값입니다. `kotlin("plugin.spring")`이 Spring 어노테이션 클래스를 open으로 컴파일하고, 이 모듈은 같은 artifact의 `allOpen` 플러그인으로 동작을 확인합니다([레슨 06의 2절](lessons/06-jvm-and-spring.md#2-기본-final과-spring-프록시-allopen)).

**3-2. JPA는 인자 없는 생성자로 엔티티를 생성합니다.** 매개변수 있는 주 생성자만 있는 Kotlin 클래스에는 인자 없는 생성자가 없고, 사용자 정의 생성자만 있는 C++ `struct`와 같은 상태입니다. `kotlin("plugin.jpa")`가 생성하는 생성자는 프로퍼티 초기값을 실행하지 않습니다([레슨 06의 3절](lessons/06-jvm-and-spring.md#3-인자-없는-생성자-noarg와-jpa)).

**3-3. null 정보가 없는 Java API 반환값은 Kotlin에서 플랫폼 타입 `String!`입니다.** 컴파일러는 null 처리를 요구하지 않고, `String` 변수에 대입하는 지점에서 NullPointerException이 발생합니다. JSpecify `@Nullable`, `@NullMarked`가 붙은 Java API는 `String?`, `String`으로 컴파일 시점 검사 대상입니다([레슨 06의 4절](lessons/06-jvm-and-spring.md#4-null-표시-플랫폼-타입과-jspecify)).

## 4. 모듈 구성: C++과 Kotlin, Java 소스를 한 모듈에서 테스트

**4-1. `stage-05-cpp-vs-kotlin` Gradle 모듈은 C++ 채점, C++ 단위 테스트, Kotlin과 Java 컴파일을 함께 실행합니다.** 채점기는 케이스 폴더 이름에 해당하는 `.cpp` 파일이 있으면 C++, 없으면 Kotlin `MainKt`를 실행합니다.

```text
stage-05-cpp-vs-kotlin/
├── build.gradle.kts               # allOpen, noArg 설정, JSpecify 의존성, benchmark 태스크
├── lessons/01~06 *.md
├── images/*.svg                   # 레슨 그림 6개, 단계 요약 그림 1개
├── src/main/cpp/lesson0N/         # 레슨 01~04, 06 C++ 예제
├── src/main/cpp/lab/cpp/          # 레슨 05 C++ 풀이 (cin) 3개
├── src/main/cpp/lab/scanf/        # 레슨 05 C++ 풀이 (scanf) 3개
├── src/main/kotlin/lesson0N/      # 레슨 01~04, 06 Kotlin 예제
├── src/main/kotlin/lab/           # 레슨 05 Kotlin 풀이 3개, Inputs.kt, Benchmark.kt
├── src/main/java/lesson06/        # 레슨 06 Java 코드 5개
├── src/test/cpp/                  # C++ 단위 테스트 5개, quiz_test.cpp
├── src/test/kotlin/               # Kotlin 테스트 9개 파일, JudgeTest.kt
└── src/test/resources/judge/      # 채점 케이스 (lab.cpp.*, lab.scanf.*, lab.kt.*, lesson04.hello)
```

**4-2. 테스트는 4종류입니다.**

| 종류 | 위치 | 테스트 수 | 대상 |
| --- | --- | --- | --- |
| 채점 케이스 | `src/test/resources/judge/<폴더>/N.in, N.out` | 31 | 레슨 05 풀이 9개의 같은 출력, 레슨 04 hello |
| C++ 단위 테스트 | `src/test/cpp/**/*_test.cpp` | 6 | 레슨 01~04, 06 C++ 동작, 퀴즈 검증 `quiz_test.cpp` |
| Kotlin 레슨 테스트 | `src/test/kotlin/lesson0N/`, `src/test/kotlin/lab/` | 41 | 레슨 01~06 Kotlin 동작, 생성 입력 출력 비교 |
| Kotlin 퀴즈 검증 | `src/test/kotlin/QuizAnswersTest.kt` | 4 | 레슨 01, 02, 03, 06 퀴즈 정답, 흔한 실수 표 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test
```

**4-3. 실행 시간과 메모리 측정은 별도 태스크이고 macOS에서 실행합니다.** 테스트 단정문에는 측정값을 사용하지 않습니다. 1회 실행에 약 2분이 걸립니다.

```bash
./gradlew :stage-05-cpp-vs-kotlin:benchmark
```

## 5. 완료 조건

- [ ] `./gradlew :stage-05-cpp-vs-kotlin:test` 통과 (82개)
- [ ] 레슨 6개의 퀴즈 정답 확인, 레슨별 연습 과제 작성
- [ ] `benchmark` 태스크 실행, 레슨 04, 05 측정 표에 본인 기기 측정값 추가
- [ ] 2~4단계 본인 풀이 3개를 Kotlin으로 작성, C++과 실행 시간 비교표 작성 (레슨 05 연습 과제 1, ROADMAP 16주차 완료 조건)
- [ ] 6단계 Kotlin 전용 설정 3가지(`plugin.spring`, `plugin.jpa`, `jackson-module-kotlin`)의 근거 테스트 확인 (레슨 06 5절)

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~03 | 2027-03-17 | 학습자 |
| 레슨 04~05, 본인 풀이 3개 비교 | 2027-03-20 | 학습자 |
| 레슨 06 | 2027-03-21 | 학습자 |
| [6단계 Spring Boot](../stage-06-spring-boot/README.md) 프로젝트 생성 | 2027-03-22 | 학습자 |
