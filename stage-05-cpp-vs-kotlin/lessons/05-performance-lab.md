# 레슨 05. 같은 알고리즘 성능 비교 실습

> **요약** (기준일 2026-11-29)
>
> - 직접 만든 알고리즘 3개(누적 합, 격자 BFS, 정렬 후 이분 탐색)를 C++과 Kotlin으로 작성했고, 채점 케이스 10개와 생성 입력 15개에서 C++ `cin`, C++ `scanf`, Kotlin 풀이의 출력이 모두 같음
> - C++ `scanf` 대비 실행 시간은 Kotlin 프로세스 1.1~2.9배, Kotlin 예열 후 0.7~1.9배이고, 같은 C++ 코드에서 입력 함수만 바꾼 차이(`cin` 대 `scanf`, macOS libc++) 3.5~12.7배보다 작음
> - 최대 RSS는 C++ `scanf` 5.9~22.6 MB, Kotlin 프로세스 94.8~218.3 MB이고 Kotlin이 4.2~30.5배
>
> | 알고리즘 | C++ `scanf` | Kotlin 프로세스 | Kotlin 예열 후 | 최대 RSS C++, Kotlin |
> | --- | --- | --- | --- | --- |
> | prefixsum (N = M = 1,000,000) | 176.5 ms | 201.7 ms | 120.2 ms | 9.9 MB, 218.3 MB |
> | gridbfs (2,000 × 2,000) | 66.9 ms | 194.2 ms | 126.9 ms | 22.6 MB, 94.8 MB |
> | sortsearch (N = M = 1,000,000) | 217.7 ms | 263.9 ms | 187.3 ms | 5.9 MB, 179.7 MB |
> | 본문 줄 수 합계 | 63줄 | 70줄 | 해당 없음 | 해당 없음 |
>
> 표의 값은 벤치마크 3회 실행의 중앙값이고 측정 조건은 5절에 있습니다.
>
> **다음 작업**: 그림의 gridbfs 막대 4개를 짧은 순서로 나열하고, 3절 측정 구간 표에서 각 막대에 포함된 단계를 확인하십시오.

![실습 알고리즘 3개의 실행 시간과 최대 RSS](../images/05-performance-lab.svg)

## 1. 실습 문제: 직접 만든 알고리즘 3개

**1-1. 세 문제는 2~4단계에서 사용한 입력 처리, 배열, 큐, 정렬, 이분 탐색을 포함합니다.** 문제와 코드는 직접 작성했습니다.

| 이름 | 알고리즘 | 입력 | 출력 | 시간 복잡도 |
| --- | --- | --- | --- | --- |
| `prefixsum` | 누적 합 | N M, 정수 N개(0~1000), 질의 M줄 `i j` | 질의마다 i번째부터 j번째까지의 합 | O(N + M) |
| `gridbfs` | 격자 BFS | N M, 길이 M의 `0`, `1` 문자열 N줄 | (1, 1)에서 (N, M)까지 시작 칸을 포함한 칸 수, 도달 불가 시 -1 | O(NM) |
| `sortsearch` | 정렬 후 이분 탐색 | N, 정수 N개, M, 질의 정수 M개 | 질의 값의 등장 횟수를 공백으로 구분 | O((N + M) log N) |

**1-2. 풀이는 언어마다 1개이고 C++은 입력 함수만 다른 버전을 1개 더 작성했습니다.** `lab/scanf/*.cpp`는 `lab/cpp/*.cpp`의 `cin`, `cout`을 `scanf`, `printf`로 바꾼 측정용 파일이고 알고리즘은 같습니다.

| 이름 | C++ `cin` | C++ `scanf` | Kotlin |
| --- | --- | --- | --- |
| `prefixsum` | [`lab/cpp/prefixsum.cpp`](../src/main/cpp/lab/cpp/prefixsum.cpp) | [`lab/scanf/prefixsum.cpp`](../src/main/cpp/lab/scanf/prefixsum.cpp) | [`lab/kt/prefixsum/Main.kt`](../src/main/kotlin/lab/kt/prefixsum/Main.kt) |
| `gridbfs` | [`lab/cpp/gridbfs.cpp`](../src/main/cpp/lab/cpp/gridbfs.cpp) | [`lab/scanf/gridbfs.cpp`](../src/main/cpp/lab/scanf/gridbfs.cpp) | [`lab/kt/gridbfs/Main.kt`](../src/main/kotlin/lab/kt/gridbfs/Main.kt) |
| `sortsearch` | [`lab/cpp/sortsearch.cpp`](../src/main/cpp/lab/cpp/sortsearch.cpp) | [`lab/scanf/sortsearch.cpp`](../src/main/cpp/lab/scanf/sortsearch.cpp) | [`lab/kt/sortsearch/Main.kt`](../src/main/kotlin/lab/kt/sortsearch/Main.kt) |

## 2. 같은 출력 확인: 채점 케이스와 생성 입력

**2-1. 채점 케이스는 언어별 폴더 3개에 같은 입력과 기대 출력을 저장합니다.** 채점기는 폴더 이름에 해당하는 `.cpp` 파일이 있으면 C++, 없으면 Kotlin `MainKt`를 실행합니다. `lab.cpp.gridbfs`는 `lab/cpp/gridbfs.cpp`, `lab.scanf.gridbfs`는 `lab/scanf/gridbfs.cpp`, `lab.kt.gridbfs`는 `lab.kt.gridbfs.MainKt`를 실행합니다. 기대 출력은 Python 전수 계산으로 만들었습니다.

| 이름 | 케이스 | 종류 | 확인 내용 |
| --- | --- | --- | --- |
| `prefixsum` | [`1.in`](../src/test/resources/judge/lab.kt.prefixsum/1.in) | 최소 크기 | N = M = 1 |
| `prefixsum` | [`2.in`](../src/test/resources/judge/lab.kt.prefixsum/2.in) | 경계값 | 값 1000 9개와 0, 전체 구간, 길이 1 구간 |
| `prefixsum` | [`3.in`](../src/test/resources/judge/lab.kt.prefixsum/3.in) | 무작위 | N = M = 300 |
| `gridbfs` | [`1.in`](../src/test/resources/judge/lab.kt.gridbfs/1.in) | 최소 크기 | 1 × 1, 출력 1 |
| `gridbfs` | [`2.in`](../src/test/resources/judge/lab.kt.gridbfs/2.in) | 경계값 | 도착 칸이 벽, 출력 -1 |
| `gridbfs` | [`3.in`](../src/test/resources/judge/lab.kt.gridbfs/3.in) | 경로 우회 | 4 × 6, 출력 15 |
| `gridbfs` | [`4.in`](../src/test/resources/judge/lab.kt.gridbfs/4.in) | 무작위 | 40 × 50, 이동 가능 칸 약 70%, 출력 95 |
| `sortsearch` | [`1.in`](../src/test/resources/judge/lab.kt.sortsearch/1.in) | 최소 크기 | N = M = 1 |
| `sortsearch` | [`2.in`](../src/test/resources/judge/lab.kt.sortsearch/2.in) | 경계값 | ±10,000,000, 중복 4개, 없는 값 |
| `sortsearch` | [`3.in`](../src/test/resources/judge/lab.kt.sortsearch/3.in) | 무작위 | N = 500, M = 400, 값 -50~50 |

**2-2. [`LabTest.kt`](../src/test/kotlin/lab/LabTest.kt)는 생성 입력에서 세 풀이의 출력을 서로 비교합니다.** 입력은 [`Inputs.kt`](../src/main/kotlin/lab/Inputs.kt)의 `generateInput(이름, 크기, seed)`로 seed 1~5를 사용하고, 크기는 prefixsum 2,000, gridbfs 60 × 60, sortsearch 2,000입니다.

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lab.LabTest"
```

## 3. 측정 구간: 프로세스 시간과 예열 후 시간

**3-1. 실행 방식 5종은 측정 구간이 다르므로 같은 표의 값을 비교할 때 포함 단계를 확인하십시오.**

| 실행 방식 | 측정 구간 | 포함 | 제외 |
| --- | --- | --- | --- |
| C++ `cin` | 프로세스 시작부터 종료까지 | 프로세스 시작, 파일 표준 입력 읽기, `cin` 해석, 계산, 출력 | 컴파일 |
| C++ `scanf` | 프로세스 시작부터 종료까지 | 위와 같음, 입력 해석은 `scanf` | 컴파일 |
| Kotlin 프로세스 | 새 JVM 시작부터 종료까지 | JVM 시작, 클래스 로드, 인터프리터 실행, JIT 컴파일, 파일 입력, 계산, 출력 | 컴파일 |
| Kotlin `-Xmx64m` | 위와 같음 | 최대 힙 64 MB 제한 | 컴파일 |
| Kotlin 예열 후 | 같은 JVM의 `main` 호출부터 반환까지 | 메모리 입력(`ByteArrayInputStream`) 해석, 계산, 메모리 출력 | JVM 시작, 예열 10회, 파일 입출력 시스템 호출 |

**3-2. 출력은 모든 방식에서 화면에 표시하지 않습니다.** 프로세스 방식은 표준 출력을 버리도록(`Redirect.DISCARD`) 연결했고, 예열 후 방식은 `ByteArrayOutputStream`에 출력합니다.

## 4. 측정 결과: 실행 시간, 메모리, 줄 수

**4-1. 실행 시간은 벤치마크 3회 실행의 값과 중앙값입니다.** 프로세스 방식은 각 실행에서 10회 측정의 중앙값, 예열 후 방식은 예열 10회 후 30회 측정의 중앙값입니다.

| 알고리즘 | 실행 방식 | 1회 실행 | 2회 실행 | 3회 실행 | 중앙값 |
| --- | --- | --- | --- | --- | --- |
| prefixsum | C++ `cin` | 2,123.6 ms | 2,239.4 ms | 2,233.6 ms | 2,233.6 ms |
| prefixsum | C++ `scanf` | 168.5 ms | 176.5 ms | 214.7 ms | 176.5 ms |
| prefixsum | Kotlin 프로세스 | 179.9 ms | 201.7 ms | 225.7 ms | 201.7 ms |
| prefixsum | Kotlin `-Xmx64m` | 183.2 ms | 192.6 ms | 201.8 ms | 192.6 ms |
| prefixsum | Kotlin 예열 후 | 120.2 ms | 117.8 ms | 130.6 ms | 120.2 ms |
| gridbfs | C++ `cin` | 234.0 ms | 234.5 ms | 238.9 ms | 234.5 ms |
| gridbfs | C++ `scanf` | 66.5 ms | 66.9 ms | 69.7 ms | 66.9 ms |
| gridbfs | Kotlin 프로세스 | 188.5 ms | 194.2 ms | 198.7 ms | 194.2 ms |
| gridbfs | Kotlin `-Xmx64m` | 182.1 ms | 179.7 ms | 193.0 ms | 182.1 ms |
| gridbfs | Kotlin 예열 후 | 124.1 ms | 126.9 ms | 127.5 ms | 126.9 ms |
| sortsearch | C++ `cin` | 1,274.8 ms | 1,399.2 ms | 1,326.3 ms | 1,326.3 ms |
| sortsearch | C++ `scanf` | 203.9 ms | 217.7 ms | 223.4 ms | 217.7 ms |
| sortsearch | Kotlin 프로세스 | 252.3 ms | 263.9 ms | 293.2 ms | 263.9 ms |
| sortsearch | Kotlin `-Xmx64m` | 262.4 ms | 290.1 ms | 283.3 ms | 283.3 ms |
| sortsearch | Kotlin 예열 후 | 178.6 ms | 187.3 ms | 189.1 ms | 187.3 ms |

**4-2. 최대 RSS는 3회 실행의 중앙값입니다.** 각 실행에서 `/usr/bin/time -l`을 3회 실행한 중앙값을 사용했고, 3회 실행 사이의 차이는 1.5 MB 이하입니다.

| 알고리즘 | C++ `cin` | C++ `scanf` | Kotlin 프로세스 | Kotlin `-Xmx64m` |
| --- | --- | --- | --- | --- |
| prefixsum | 9.9 MB | 9.9 MB | 218.3 MB | 112.0 MB |
| gridbfs | 25.2 MB | 22.6 MB | 94.8 MB | 95.3 MB |
| sortsearch | 5.9 MB | 5.9 MB | 179.7 MB | 115.7 MB |

**4-3. 중앙값 기준 비율은 아래와 같습니다.**

| 알고리즘 | C++ `cin` / `scanf` | Kotlin 프로세스 / C++ `scanf` | Kotlin 예열 후 / C++ `scanf` | Kotlin RSS / C++ `scanf` RSS |
| --- | --- | --- | --- | --- |
| prefixsum | 12.7배 | 1.14배 | 0.68배 | 22.1배 |
| gridbfs | 3.5배 | 2.90배 | 1.90배 | 4.2배 |
| sortsearch | 6.1배 | 1.21배 | 0.86배 | 30.5배 |

**4-4. 본문 줄 수는 prefixsum, gridbfs가 같고 sortsearch는 Kotlin이 7줄 많습니다.** C++은 STL `lower_bound`, `upper_bound`를 호출하고 Kotlin은 같은 결과의 `lowerBound` 함수(7줄)를 직접 작성했습니다. 줄 수는 빈 줄, 주석, `#include`, `using namespace`, `package`, `import` 줄을 제외하고 `benchmark` 태스크가 계산합니다.

| 이름 | C++ `cin` | Kotlin |
| --- | --- | --- |
| `prefixsum` | 17줄 | 17줄 |
| `gridbfs` | 29줄 | 29줄 |
| `sortsearch` | 17줄 | 24줄 |
| 합계 | 63줄 | 70줄 |

## 5. 측정 조건: 기기, OS, 컴파일러, JDK, 입력, 반복

**5-1. 모든 측정값은 아래 조건에서 `benchmark` 태스크를 연속 3회 실행한 결과입니다.** 측정 중 다른 빌드 작업은 실행하지 않았습니다.

| 항목 | 값 |
| --- | --- |
| 기기 | Apple M4 Pro, CPU 코어 14개, 메모리 24 GB |
| OS | macOS 27.2.1 (Darwin 27.2.0, arm64) |
| C++ 컴파일러 | Apple clang 21.0.0, `c++ -std=c++17 -O2`, 표준 라이브러리 libc++ |
| JDK | Eclipse Temurin 17.0.14, 기본 JVM 옵션 (G1 GC, 초기 힙 384 MiB, 최대 힙 6 GiB) |
| Kotlin | 2.4.21, 클래스 파일 버전 61.0 |
| 입력 | `generateInput(이름, 크기, seed = 1)`, prefixsum 17,775,169바이트, gridbfs 4,002,010바이트, sortsearch 8,966,309바이트 |
| 프로세스 시간 | `ProcessBuilder` 시작부터 `waitFor()` 반환까지, 10회 중앙값 |
| 최대 RSS | `/usr/bin/time -l`의 `maximum resident set size`, 3회 중앙값 |
| 예열 후 시간 | 같은 JVM에서 예열 10회 후 30회 측정의 중앙값 |
| 측정일 | 2026-11-29 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:benchmark
```

**5-2. 이 측정은 macOS에서만 실행됩니다.** `Benchmark.kt`는 macOS `/usr/bin/time -l` 출력 형식을 해석합니다. Linux g++(libstdc++) 환경의 `cin` 해석 시간은 측정하지 않았으므로 4-3절의 `cin` / `scanf` 비율을 채점 서버에 적용하지 마십시오.

## 6. 결과 해석: 입력 함수, JVM 시작, 박싱, Kotlin 선택 기준

**6-1. 이 기기에서 실행 시간에 가장 큰 영향을 준 요인은 언어가 아니라 C++ 입력 함수입니다.** 같은 알고리즘에서 `cin`을 `scanf`로 바꾸면 prefixsum은 2,233.6 ms에서 176.5 ms로 감소했습니다. 정수 300만 개를 읽는 prefixsum과 정수 200만 개를 읽는 sortsearch의 비율(12.7배, 6.1배)이 문자열 2,000줄을 읽는 gridbfs의 비율(3.5배)보다 큽니다.

**6-2. Kotlin 프로세스와 예열 후 시간의 차이는 67.3~81.5 ms입니다.** 이 차이에는 JVM 시작(hello 기준 22.2 ms), 클래스 로드, 1회차 인터프리터 실행과 JIT 컴파일, 파일 입력 시스템 호출이 포함됩니다(레슨 04).

**6-3. C++ `scanf`가 Kotlin 예열 후보다 빠른 알고리즘은 gridbfs 1개이고 차이는 1.90배입니다.** Kotlin 풀이의 큐는 `ArrayDeque<Int>`이고 원소를 `Integer` 객체로 저장합니다(레슨 03 6절). C++ 큐 원소 `pair<int, int>`는 값입니다. 큐를 `IntArray` 기반으로 바꾼 측정은 11절 연습 과제입니다.

**6-4. Kotlin을 선택하는 근거는 실행 성능이 아니라 언어 기능과 Java 생태계 호환입니다.** Kotlin은 JVM에서 실행되므로 시작 시간, 메모리, 예열 특성은 JVM의 특성입니다. 보관 브랜치 `archive/stage-05-java-kotlin`의 2026-11-27 측정에서 같은 알고리즘 3개의 Kotlin, Java 실행 시간 중앙값 차이는 3회 모두 1.3 ms 이하였습니다.

| 기준 | C++17 | Kotlin | 이 저장소의 선택 |
| --- | --- | --- | --- |
| 1회 실행 시간 | JVM 시작 없음 | JVM 시작 22.2 ms, 예열 전 실행 | 코딩 테스트: C++ |
| 메모리 | 5.9~22.6 MB | 94.8~218.3 MB | 코딩 테스트: C++ |
| null 검사 | 실행 시점 (정의되지 않은 동작) | 컴파일 시점 (레슨 06) | 백엔드: Kotlin |
| 값 객체 선언 | `operator==` 직접 정의 | `data class` 자동 생성 (레슨 01) | 백엔드: Kotlin |
| Spring, JPA, Jackson 사용 | 해당 없음 | 직접 호출 (레슨 06) | 백엔드: Kotlin |
| 장시간 실행 서버 | 해당 없음 | 예열 후 시간 적용 | 백엔드: Kotlin |

## 7. C++과 Kotlin 코드 비교: 정렬 후 이분 탐색

**7-1. 두 코드는 같은 입력에서 같은 개수 목록을 출력합니다.** C++은 [`lab/cpp/sortsearch.cpp`](../src/main/cpp/lab/cpp/sortsearch.cpp), Kotlin은 [`lab/kt/sortsearch/Main.kt`](../src/main/kotlin/lab/kt/sortsearch/Main.kt)의 본문입니다.

```cpp
vector<int> a(n);
for (auto& x : a) cin >> x;
sort(a.begin(), a.end());
for (int q = 0; q < m; q++) {
    int x;
    cin >> x;
    auto count = upper_bound(a.begin(), a.end(), x) - lower_bound(a.begin(), a.end(), x);
    cout << count << (q + 1 == m ? '\n' : ' ');
}
```

```kotlin
val a = IntArray(n) { st.nextToken().toInt() }
a.sort()
val sb = StringBuilder()
repeat(m) {
    val x = qt.nextToken().toInt()
    sb.append(lowerBound(a, x + 1) - lowerBound(a, x)).append(' ')
}
println(sb.trimEnd())
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 배열 | `vector<int> a(n)` | `IntArray(n) { ... }` |
| 입력 | `cin >> x` | `StringTokenizer`, `toInt()` |
| 정렬 | `sort(a.begin(), a.end())` | `a.sort()` |
| 개수 계산 | `upper_bound - lower_bound` (STL) | `lowerBound(x + 1) - lowerBound(x)` (직접 작성) |
| 출력 | `cout`, 마지막 원소 뒤 줄바꿈 | `StringBuilder` 후 1회 출력, `trimEnd()` |

## 8. 예제 코드와 테스트

| 파일 | 내용 |
| --- | --- |
| `lab/cpp/*.cpp`, `lab/scanf/*.cpp`, `lab/kt/*/Main.kt` | 1-2절 표의 풀이 9개 |
| [`lab/Inputs.kt`](../src/main/kotlin/lab/Inputs.kt) | 실습 이름 목록, seed 기반 입력 생성 |
| [`lab/Benchmark.kt`](../src/main/kotlin/lab/Benchmark.kt) | 레슨 03 박싱, 레슨 04 시작 시간과 예열, 레슨 05 실행 시간과 RSS, 줄 수 측정 |
| [`lab/LabTest.kt`](../src/test/kotlin/lab/LabTest.kt) | 생성 입력 15개에서 세 풀이 출력 비교, 테스트 3개 |
| `src/test/resources/judge/lab.*` | 채점 케이스 30개 (10개 × 언어 폴더 3개) |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "JudgeTest"
```

## 9. 퀴즈

**Q1.** prefixsum에서 C++ `cin` 버전이 2,233.6 ms, `scanf` 버전이 176.5 ms입니다. 두 버전의 알고리즘이 같다는 근거와 시간 차이의 원인은 무엇입니까?

<details><summary>정답</summary>

두 파일은 입출력 호출만 다르고, 채점 케이스 10개와 생성 입력 15개에서 출력이 같습니다(`JudgeTest`, `LabTest`). 시간 차이는 macOS libc++의 `cin >> int` 해석 시간입니다. 정수 300만 개를 읽는 prefixsum의 비율(12.7배)이 가장 큽니다.

</details>

**Q2.** gridbfs의 Kotlin 프로세스 시간 194.2 ms와 예열 후 시간 126.9 ms의 차이 67.3 ms에는 어떤 단계가 포함됩니까?

<details><summary>정답</summary>

JVM 시작(hello 기준 22.2 ms), 클래스 로드, 1회차 인터프리터 실행과 JIT 컴파일, 파일 입력 시스템 호출입니다. 예열 후 시간은 같은 JVM에서 10회 예열한 뒤 메모리 입력으로 측정합니다.

</details>

**Q3.** prefixsum에 `-Xmx64m`을 지정하면 최대 RSS가 218.3 MB에서 112.0 MB로 감소하고 실행 시간은 201.7 ms에서 192.6 ms입니다. 이 결과에서 확인할 수 있는 사항은 무엇입니까?

<details><summary>정답</summary>

기본 설정의 RSS는 프로그램이 필요한 최소 메모리가 아니라 최대 힙 6 GiB 범위에서 GC 정책이 확장한 힙을 포함한 값입니다. 최대 힙을 64 MB로 제한해도 실행 시간 변화는 3회 실행 범위(179.9~225.7 ms) 안입니다.

</details>

## 10. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| C++ 입력 함수를 바꾸지 않고 언어 성능 비교 | macOS에서 `cin` 해석 시간 포함 (prefixsum 12.7배) | 입력 함수가 같은 조건 추가 측정 |
| 언어마다 다른 입력으로 측정 | 비교 불가 | 같은 `generateInput` seed |
| 출력 일치 확인 없이 시간 비교 | 다른 계산의 시간 비교 | `JudgeTest`, `LabTest` 통과 후 측정 |
| 1회 측정값 기록 | 회차 변동 반영 안 됨 (prefixsum `scanf` 168.5~214.7 ms) | 여러 회 측정 중앙값, 3회 실행 범위 표기 |
| Kotlin 예열 후 시간을 채점 시간으로 간주 | JVM 시작과 예열 제외 | 채점 조건은 Kotlin 프로세스 시간 |
| JVM 기본 RSS를 필요 메모리로 간주 | 힙 확장분 포함 (prefixsum 218.3 MB, `-Xmx64m` 112.0 MB) | 최대 힙 지정 측정 추가 |

## 11. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| 2~4단계 본인 풀이 3개를 Kotlin으로 작성 | `lab.cpp.<이름>`, `lab.kt.<이름>` 케이스 폴더, `labNames`와 `generateInput`에 추가 | 각 풀이의 채점 케이스 | `JudgeTest`, `LabTest` 통과, 4-1절 형식 시간표 (16주차 완료 조건) |
| gridbfs Kotlin 큐를 `IntArray` 기반으로 변경 | 앞, 뒤 인덱스 2개, 크기 N × M | `gridbfs.in` (2,000 × 2,000) | 출력 일치, Kotlin 예열 후 시간을 126.9 ms와 비교 |
| Kotlin 입력을 `DataInputStream` 직접 해석으로 변경 | 바이트 단위 정수 해석 함수 작성 | `prefixsum.in` | 출력 일치, Kotlin 프로세스 시간을 201.7 ms와 비교 |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 1 (본인 풀이 3개 비교표 작성) | 2027-03-20 | 학습자 |
| 연습 과제 2, 3 측정값 기록 | 2027-03-20 | 학습자 |
| [레슨 06. JVM과 Spring 준비](06-jvm-and-spring.md) | 2027-03-21 | 학습자 |
