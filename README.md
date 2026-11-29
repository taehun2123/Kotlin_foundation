# Kotlin_foundation

> **요약** (기준일 2026-11-27)
>
> - 20주 학습 계획: Kotlin 기초, C++ 알고리즘 패턴, C++과 Kotlin 비교, Spring Boot 기초와 심화
> - 알고리즘 범위: 바킹독 실전 알고리즘 강좌 0x00~0x1F 32강과 부록 A~E 5편
> - 채점 방식: 저장소 안 테스트 케이스 채점(`./gradlew test`)과 BOJ 제출 병행
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 사용 언어 | 2~4단계 C++17, 1, 6, 7단계 Kotlin | 2026-11-29 알고리즘 단계를 Kotlin에서 C++로 변경 |
> | 기간 | 20주 (2026-11-30 ~ 2027-04-18) | 4개월 목표에 알고리즘 2주 연장 (2026-11-27 결정) |
> | 학습 시간 | 400시간 | 주 20시간 × 20주 |
> | 알고리즘 문제 | 325문제 (필수 216, 권장 109) | 문제집 전체 484문제 중 67.1% |
> | 작성 완료 단계 | 1단계(레슨 8개, 테스트 58개), 2단계(레슨 12개, 테스트 68개), 3단계(레슨 11개, 테스트 71개), 4단계(레슨 12개, 테스트 53개), 5단계(레슨 6개, 테스트 82개), 6단계(레슨 7개, 테스트 51개), 7단계(레슨 8개, 테스트 89개) | 전체 7단계, 레슨 64개, 테스트 476개 |
> | 학습 사이트 | [taehun2123.github.io/Kotlin_foundation](https://taehun2123.github.io/Kotlin_foundation/) | main 푸시마다 채점 후 자동 배포 |
>
> **다음 작업**: [1단계 레슨 01](stage-01-kotlin-basics/lessons/01-hello-kotlin.md)부터 진행하십시오.

<ProgressSummary />

![20주 로드맵](images/roadmap.svg)

## 1. 단계 구성: 7단계, 20주

**1-1. 이 저장소는 Kotlin 문법에서 Spring Boot 운영 주제까지 7단계로 나눕니다.** 코딩 테스트용 알고리즘(2~4단계)은 C++, 백엔드(1, 6, 7단계)는 Kotlin으로 진행하고, 5단계에서 두 언어를 비교합니다. 2~4단계의 풀이 기록은 6단계 API의 데이터가 됩니다.

| 단계 | 주차 | 시간 | 내용 | 결과물 | 상태 |
| --- | --- | --- | --- | --- | --- |
| [1. Kotlin 기초](stage-01-kotlin-basics/README.md) | 1~2주 | 40시간 | 문법 8개 레슨, BOJ 27문제 | 예제 코드, 테스트 58개 | 작성 완료 |
| [2. 알고리즘 I](stage-02-algorithm-basics/README.md) | 3~7주 | 100시간 | 0x00~0x0D 자료구조, BFS, DFS, 재귀, 백트래킹, 시뮬레이션 | 기본 120문제 풀이, 레슨 12개, 테스트 68개 | 작성 완료 |
| [3. 알고리즘 II](stage-03-algorithm-techniques/README.md) | 8~12주 | 100시간 | 0x0E~0x15, 부록 A~C 정렬, DP, 그리디, 수학, 이분탐색, 해시 | 기본 132문제 풀이, 레슨 11개, 테스트 71개 | 작성 완료 |
| [4. 알고리즘 III](stage-04-algorithm-advanced/README.md) | 13~15주 | 60시간 | 0x16~0x1F, 부록 D~E 트리, 그래프, 최단 경로, 문자열, DP 심화 | 기본 73문제 풀이, 레슨 12개, 테스트 53개 | 작성 완료 |
| [5. C++과 Kotlin](stage-05-cpp-vs-kotlin/README.md) | 16주 | 20시간 | 문법 대응, 메모리 모델, STL과 컬렉션, 실행 성능, JVM과 Spring 준비 | 레슨 6개, 테스트 82개, 성능 측정 실습 | 작성 완료 |
| [6. Spring Boot](stage-06-spring-boot/README.md) | 17~18주 | 40시간 | 프로젝트 구성, DI, REST, JPA, 테스트 | 풀이 기록 API, 레슨 7개, 테스트 51개 | 작성 완료 |
| [7. Spring Boot 심화](stage-07-spring-boot-deep/README.md) | 19~20주 | 40시간 | 트랜잭션, N+1, 동적 쿼리, 보안, 코루틴, 캐시, 운영 | 풀이 기록 API 확장, 레슨 8개, 테스트 89개 | 작성 완료 |

주차별 세부 일정과 문제 수 산정 근거는 [ROADMAP.md](ROADMAP.md)에 있습니다.

## 2. 학습 방식: 그림, 예제, 테스트, 문제 순서

**2-1. 모든 레슨은 같은 순서로 구성합니다.** 그림으로 개념을 먼저 확인하고, 예제 코드를 실행한 뒤, 테스트와 퀴즈로 이해 여부를 점검합니다.

| 순서 | 구성 요소 | 위치 |
| --- | --- | --- |
| 1 | 그림 | `stage-XX/images/*.svg` |
| 2 | 설명과 언어 비교 | `stage-XX/lessons/*.md` |
| 3 | 예제 코드 | Kotlin `src/main/kotlin`, C++ `src/main/cpp` |
| 4 | 예제 검증 테스트 | Kotlin `src/test/kotlin`, C++ `src/test/cpp` |
| 5 | 퀴즈와 흔한 실수 | 각 레슨 문서 하단 |
| 6 | BOJ 문제 | 각 레슨 문서의 연습 문제 표 |

**2-2. 알고리즘 문제는 C++로 풀고 저장소 테스트로 먼저 채점한 뒤 BOJ에 제출합니다.** BOJ는 2026-04-19에 서비스 종료 공지를 게시했습니다. BOJ 접속이 불가능해도 저장소 채점은 동작합니다. 절차는 [2단계 README의 3절](stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)에 있습니다.

**2-3. 풀이 현황은 사이트의 [문제 현황](problems.md) 페이지에 표시됩니다.** 저장소 채점을 통과한 문제는 자동으로 체크됩니다. BOJ에서 맞은 문제는 [accepted.txt](accepted.txt)에 번호를 한 줄씩 추가하면 BOJ 맞음으로 체크됩니다. BOJ 공식 API가 없고 solved.ac API는 자동 요청을 403으로 거부하므로 BOJ 결과는 수동으로 기록합니다.

## 3. 실행 방법: JDK 17 이상, C++17 컴파일러, Gradle Wrapper

**3-1. JDK 17 이상과 C++17 컴파일러가 필요합니다.** Gradle은 Wrapper(`./gradlew`)로 실행하므로 별도 설치가 필요하지 않습니다. C++ 풀이는 테스트 실행 중 `c++ -std=c++17 -O2`로 컴파일합니다. 컴파일러는 macOS에서 Apple clang, Linux에서 g++입니다. Apple clang에는 `<bits/stdc++.h>`가 없으므로 저장소의 대체 헤더(`judge/cpp-include`)를 함께 전달합니다.

```bash
./gradlew test
```

```bash
./gradlew :stage-01-kotlin-basics:test
```

| 항목 | 버전 | 확인일 |
| --- | --- | --- |
| Kotlin | 2.4.21 | 2026-11-27 |
| Gradle | 9.9.2 | 2026-11-27 |
| JUnit | 6.1.3 | 2026-11-27 |
| JSpecify (5단계) | 1.0.0 | 2026-11-29 |
| C++ | C++17, 로컬 Apple clang 21.0.0, CI g++ | 2026-11-29 |
| Spring Boot (6~7단계) | 4.2.0 (Spring Framework 7.1.0, Hibernate 7.4.15, Jackson 3.1.8, H2 2.5.252) | 2026-11-29 |
| VitePress (학습 사이트) | 1.6.4 | 2026-11-27 |
| 7단계 추가 라이브러리 | Kotlin JDSL 3.9.0, Spring Security 7.2.0, kotlinx-coroutines 1.11.0, Caffeine 3.3.1, Testcontainers 2.0.5 | 2026-11-29 |

IntelliJ IDEA에서는 프로젝트 폴더를 열고 `fun main()` 왼쪽의 실행 아이콘으로 각 예제를 실행하십시오.

**3-2. 학습 사이트는 Node.js 18 이상에서 로컬로 확인합니다.** 채점 결과를 사이트에 표시하려면 `./gradlew test`를 먼저 실행하십시오.

```bash
npm install
```

```bash
npm run docs:dev
```

## 4. 저장소 구조: 단계별 폴더와 공용 채점 모듈

```text
Kotlin_foundation/
├── README.md, ROADMAP.md, AGENTS.md
├── index.md, problems.md           # 사이트 홈(README 포함), 문제 현황
├── accepted.txt                    # BOJ 맞은 문제 번호 기록
├── .vitepress/                     # 사이트 설정, 테마, 문제집 데이터(problems.json)
├── .github/workflows/site.yml      # 채점 후 GitHub Pages 배포
├── images/roadmap.svg
├── judge/                          # 공용 채점 모듈 (Kotlin, C++ 입출력 케이스 비교, bits/stdc++.h 대체 헤더)
├── stage-01-kotlin-basics/         # Gradle 모듈: 레슨 문서, 그림, 예제, 테스트
│   ├── lessons/01~08 *.md
│   ├── images/*.svg
│   └── src/{main,test}/kotlin
├── stage-02-algorithm-basics/      # C++ 템플릿, 예제, 채점 케이스 (src/main/cpp, src/test/cpp)
├── stage-03-algorithm-techniques/  # C++ 템플릿, 예제, 채점 케이스
├── stage-04-algorithm-advanced/
├── stage-05-cpp-vs-kotlin/         # C++과 Kotlin 예제, 성능 측정 태스크
├── stage-06-spring-boot/           # 풀이 기록 API (Spring Boot, JPA, H2)
└── stage-07-spring-boot-deep/      # 풀이 기록 API 확장 (보안, 캐시, Testcontainers, 측정)
```

## 5. 레퍼런스와 저작권: 원문 링크만 기록

**5-1. 알고리즘 단계의 원문은 바킹독 블로그 [실전 알고리즘 강좌](https://blog.encrypted.gg/category/%EA%B0%95%EC%A2%8C/%EC%8B%A4%EC%A0%84%20%EC%95%8C%EA%B3%A0%EB%A6%AC%EC%A6%98)입니다.** 이 저장소는 강의 본문과 BOJ 문제 본문을 복사하지 않습니다. 강의 제목과 링크, 직접 작성한 설명과 코드(Kotlin, C++)만 기록합니다. 강의 코드는 C++이지만 그대로 옮기지 않고 직접 구현합니다.

| 자료 | 주소 | 용도 |
| --- | --- | --- |
| 실전 알고리즘 강좌 | blog.encrypted.gg | 강의 원문 |
| basic-algo-lecture | github.com/encrypted-def/basic-algo-lecture | 문제집 목록, C++ 정답 코드 |
| Kotlin 공식 문서 | kotlinlang.org/docs | 문법 레퍼런스 |
| Spring Boot 공식 문서 | docs.spring.io/spring-boot | 6~7단계 레퍼런스 |

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 1단계 레슨 01~04 학습, BOJ 20문제 | 2026-12-06 | 학습자 |
| 1단계 레슨 05~08 학습, BOJ 7문제 | 2026-12-13 | 학습자 |
| 2단계 0x03~0x08 C++ 풀이 | 2026-12-20 | 학습자 |
| BOJ 종료 일정 확인, 대체 제출처 결정 | 미정 | 학습자 |
