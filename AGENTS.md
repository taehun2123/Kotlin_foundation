# AGENTS.md

Kotlin 20주 학습 저장소의 작업 규칙입니다. 사람과 AI 도구 모두 이 문서를 기준으로 작업합니다.

## 1. 저장소 구조

| 경로 | 내용 |
| --- | --- |
| `README.md` | 전체 요약, 단계 표, 실행 방법 |
| `ROADMAP.md` | 20주 주차별 일정, 문제 수와 시간 산정 근거 |
| `images/` | 루트 문서 그림 |
| `judge/` | 공용 채점 모듈 (`runWithStdio`, `normalize`, `judgeCases`) |
| `stage-NN-*/README.md` | 단계 요약, 레슨 목록, 완료 조건 |
| `stage-NN-*/lessons/` | 레슨 문서 |
| `stage-NN-*/images/` | 단계 그림 (SVG) |
| `stage-NN-*/src/` | 단계 Gradle 모듈 소스 (코드가 있는 단계만) |

## 2. 명령

| 목적 | 명령 |
| --- | --- |
| 전체 테스트 | `./gradlew test` |
| 단계 테스트 | `./gradlew :stage-01-kotlin-basics:test` |
| 입출력 채점만 실행 | `./gradlew :stage-01-kotlin-basics:test --tests "JudgeTest"` |
| SVG 문법 검사 | `xmllint --noout <파일>.svg` |

## 3. 단계 모듈 추가 절차

1. `settings.gradle.kts`에 `include("stage-NN-이름")`을 추가하십시오.
2. `stage-01-kotlin-basics/build.gradle.kts`를 새 단계 폴더에 복사하십시오.
3. 입출력 채점이 필요하면 `stage-01-kotlin-basics/src/test/kotlin/JudgeTest.kt`를 복사하십시오.
4. 풀이 파일은 `src/main/kotlin/boj/p<번호>/Main.kt`, 첫 줄은 `package boj.p<번호>`로 작성하십시오.
5. 채점 케이스는 `src/test/resources/judge/boj.p<번호>/N.in`, `N.out`으로 작성하십시오.
6. 입력 객체(`BufferedReader`)는 `main()` 안에서 생성하십시오. 채점기는 같은 JVM에서 케이스를 연속 실행합니다.

## 4. 문서 작성 규칙

- 문체: 공학 문서체입니다. 설명은 "~입니다", 절차는 "~하십시오"로 끝냅니다. 비유와 의인화는 쓰지 않습니다.
- 형식: 제목 아래 `> **요약** (기준일 YYYY-MM-DD)` 블록, `## 번호. 주제: 결론` 절 제목, 문서 끝 다음 작업 표(작업, 기한, 담당)를 사용합니다.
- 표 칸과 제목은 명사형으로 끝냅니다. 나열은 쉼표를 사용합니다.
- 레슨 문서 구성: 요약, 그림, 개념 절, 예제 코드 링크, Java 비교, 퀴즈(`<details>` 정답), 흔한 실수 표, BOJ 문제 표, 다음 작업 순서입니다.
- 퀴즈 정답과 흔한 실수 표의 동작은 `QuizAnswersTest.kt`에 테스트로 추가합니다.
- 저작권: 블로그 강의 본문, BOJ 문제 본문과 예제를 복사하지 않습니다. 제목, 링크, 직접 작성한 설명과 코드만 기록합니다.

## 5. 그림 작성 규칙

- 형식: SVG, `viewBox`와 `width`, `height` 지정, 흰 배경 둥근 사각형(`rx="14"`), `<title>` 포함입니다.
- 글꼴: 본문 `'Apple SD Gothic Neo', 'Noto Sans KR', 'Malgun Gothic', sans-serif`, 코드 `'JetBrains Mono', Menlo, Consolas, monospace`입니다.
- 색: Kotlin `#7F52FF`, 알고리즘 `#2563EB`, Java `#E76F00`, Spring `#6DB33F`입니다.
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
