# AGENTS.md

Kotlin 20주 학습 저장소의 작업 규칙입니다. 사람과 AI 도구 모두 이 문서를 기준으로 작업합니다.

## 1. 저장소 구조

| 경로 | 내용 |
| --- | --- |
| `README.md` | 전체 요약, 단계 표, 실행 방법 |
| `ROADMAP.md` | 20주 주차별 일정, 문제 수와 시간 산정 근거 |
| `images/` | 루트 문서 그림 |
| `index.md`, `problems.md` | 사이트 홈(README 포함), 문제 현황 페이지 |
| `accepted.txt` | BOJ 맞은 문제 번호 (한 줄에 1개) |
| `.vitepress/` | 사이트 설정, 테마 컴포넌트, 문제집 데이터 `data/problems.json` |
| `.github/workflows/site.yml` | main 푸시 시 채점 후 GitHub Pages 배포 |
| `judge/` | 공용 채점 모듈 (`judgeCases`, `cppTests`, `compileCpp`), `cpp-include/bits/stdc++.h` 대체 헤더 |
| `stage-NN-*/README.md` | 단계 요약, 레슨 목록, 완료 조건 |
| `stage-NN-*/lessons/` | 레슨 문서 |
| `stage-NN-*/images/` | 단계 그림 (SVG) |
| `stage-NN-*/src/` | 단계 Gradle 모듈 소스. 1, 6, 7단계 Kotlin, 2~4단계 C++(`src/main/cpp`), 5단계 C++과 Kotlin |

## 2. 명령

| 목적 | 명령 |
| --- | --- |
| 전체 테스트 | `./gradlew test` |
| 단계 테스트 | `./gradlew :stage-01-kotlin-basics:test` |
| 입출력 채점만 실행 | `./gradlew :stage-01-kotlin-basics:test --tests "JudgeTest"` |
| SVG 문법 검사 | `xmllint --noout <파일>.svg` |
| C++과 Kotlin 성능 측정 (macOS) | `./gradlew :stage-05-cpp-vs-kotlin:benchmark` |
| Spring 심화 응답 시간, 처리량 측정 | `./gradlew :stage-07-spring-boot-deep:measure` |
| 컨테이너 통합 테스트 | Docker 실행 중이면 `./gradlew test`에 포함, 없으면 건너뜀, CI에서는 항상 실행 |
| 사이트 로컬 실행 | `npm install` 후 `npm run docs:dev` |
| 사이트 빌드 (끊긴 링크 검사 포함) | `npm run docs:build` |

## 3. 단계 모듈과 풀이 파일 규칙

**3-1. C++ 단계(2~5단계)는 아래 경로를 사용합니다.** 모듈 구성(`build.gradle.kts`, `src/test/kotlin/JudgeTest.kt`)은 main에 이미 있습니다. 새 C++ 단계를 추가할 때는 `stage-02-algorithm-basics`의 두 파일을 복사하십시오.

| 종류 | 경로 | 판정 |
| --- | --- | --- |
| BOJ 풀이 | `src/main/cpp/boj/p<번호>.cpp` | 채점 케이스 비교, 사이트 문제 현황 집계 |
| 예제 문제 풀이 | `src/main/cpp/example/<주제>/<이름>.cpp` | 채점 케이스 비교 |
| 템플릿 | `src/main/cpp/template/<이름>.hpp` | 단위 테스트에서 include |
| 단위 테스트 | `src/test/cpp/**/<이름>_test.cpp` | `assert` 실패 또는 종료 코드 0 이외면 실패 |
| 채점 케이스 | `src/test/resources/judge/<경로를 점으로 연결>/N.in`, `N.out` | 예: `boj.p1000`, `example.bfs.distance` |

- 컴파일 명령은 `c++ -std=c++17 -O2 -I src/main/cpp -I ../judge/cpp-include`입니다. 환경 변수 `CXX`로 컴파일러를 바꿀 수 있습니다.
- `<bits/stdc++.h>`는 macOS에서 `judge/cpp-include`의 대체 헤더로 처리됩니다.
- 시간 제한은 케이스당 10초이고, 표준 오류 출력은 채점에서 무시합니다.
- 같은 입력을 여러 언어로 채점할 때는 케이스 폴더를 언어별로 나눕니다(예: `lab.cpp.prefixsum`, `lab.kt.prefixsum`). C++ 파일이 없는 폴더는 Kotlin `<패키지>.MainKt`로 채점합니다.

**3-2. Kotlin 단계(1, 6, 7단계)는 아래 규칙을 사용합니다.**

1. `settings.gradle.kts`에 `include("stage-NN-이름")`을 추가하고 `stage-01-kotlin-basics/build.gradle.kts`를 복사하십시오.
2. 입출력 채점이 필요하면 `stage-01-kotlin-basics/src/test/kotlin/JudgeTest.kt`를 복사하십시오.
3. 풀이 파일은 `src/main/kotlin/boj/p<번호>/Main.kt`, 첫 줄은 `package boj.p<번호>`로 작성하십시오.
4. 입력 객체(`BufferedReader`)는 `main()` 안에서 생성하십시오. 채점기는 같은 JVM에서 케이스를 연속 실행합니다.

## 4. 문서 작성 규칙

- 문체: 공학 문서체입니다. 설명은 "~입니다", 절차는 "~하십시오"로 끝냅니다. 비유와 의인화는 쓰지 않습니다.
- 형식: 제목 아래 `> **요약** (기준일 YYYY-MM-DD)` 블록, `## 번호. 주제: 결론` 절 제목, 문서 끝 다음 작업 표(작업, 기한, 담당)를 사용합니다.
- 표 칸과 제목은 명사형으로 끝냅니다. 나열은 쉼표를 사용합니다.
- 레슨 문서 구성: 요약, 그림, 개념 절, 예제 코드 링크, 언어 비교(Kotlin 단계는 Java, C++ 단계는 Kotlin), 퀴즈(`<details>` 정답), 흔한 실수 표, BOJ 문제 표, 다음 작업 순서입니다.
- 퀴즈 정답과 흔한 실수 표의 동작은 테스트로 추가합니다. Kotlin 단계는 `QuizAnswersTest.kt`, C++ 단계는 `src/test/cpp/quiz_test.cpp`입니다.
- 저작권: 블로그 강의 본문, BOJ 문제 본문과 예제를 복사하지 않습니다. 제목, 링크, 직접 작성한 설명과 코드만 기록합니다.

## 5. 그림 작성 규칙

- 형식: SVG, `viewBox`와 `width`, `height` 지정, 흰 배경 둥근 사각형(`rx="14"`), `<title>` 포함입니다.
- 글꼴: 본문 `'Apple SD Gothic Neo', 'Noto Sans KR', 'Malgun Gothic', sans-serif`, 코드 `'JetBrains Mono', Menlo, Consolas, monospace`입니다.
- 색: Kotlin `#7F52FF`, 알고리즘과 C++ 코드 `#2563EB`, 보조 강조 `#0F766E`, Java `#E76F00`, Spring `#6DB33F`입니다.
- CSS 클래스에 `fill`이 있는 텍스트의 색을 바꿀 때는 `fill` 속성 대신 `style="fill:#색"`을 사용합니다. CSS 규칙이 `fill` 속성보다 우선합니다.
- 작성 후 Chrome 헤드리스로 렌더링하여 겹침을 확인합니다.

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --hide-scrollbars --window-size=960,600 --screenshot=out.png "file://$PWD/images/roadmap.svg"
```

## 6. 변경 시 갱신 대상

| 변경 | 갱신할 문서 |
| --- | --- |
| 테스트 추가, 삭제 | `README.md` 요약 표, 단계 README 요약 표의 테스트 수 |
| 레슨 추가, 시간 변경 | 단계 README 레슨 표, `ROADMAP.md` 주차 표 |
| 단계 모듈 추가 | `settings.gradle.kts`, `README.md` 4절 구조, 단계 README 상태 |
| 의존성 버전 변경 | `README.md` 3절 버전 표 |
| 사이트 설정, 배포 방식 변경 | `README.md` 3절, 이 문서 7절 |

## 7. 학습 사이트 규칙

- 사이드바는 `stage-*/README.md`와 `lessons/*.md`의 첫 `#` 제목으로 자동 생성합니다. 레슨 추가 시 설정 수정이 필요 없습니다.
- `README.md`의 `<ProgressSummary />` 줄을 유지하십시오. 사이트 홈의 진행률 표시이고 GitHub 화면에서는 표시되지 않습니다.
- 앵커는 GitHub 규칙과 같게 생성하므로 `#3-풀이-작성-절차-저장소-채점-후-boj-제출` 형식 링크를 그대로 사용합니다.
- 문서 안의 `.kt`, `.kts`, `.java`, `.cpp`, `.hpp`, `.h`, `.in`, `.out`, `.txt` 상대 링크는 사이트에서 GitHub 파일 링크로 변환됩니다.
- 채점 테스트 이름 형식 `boj.p<번호>/N.in`과 클래스 이름 `JudgeTest`는 사이트의 문제별 통과 집계에 사용하므로 변경하지 마십시오.
- 문제 현황의 "풀이" 링크는 `src/main/cpp/boj/p<번호>.cpp`와 `src/main/kotlin/boj/p<번호>/Main.kt`를 감지합니다.
- `.vitepress/data/problems.json`은 2026-11-27에 basic-algo-lecture 문제집 33개 파일을 집계한 데이터입니다. 빌드 시 재수집하지 않습니다.
- BOJ 결과는 자동으로 가져오지 않습니다. BOJ는 공식 API가 없고 solved.ac API는 자동 요청에 403을 반환합니다(2026-11-27 확인).
