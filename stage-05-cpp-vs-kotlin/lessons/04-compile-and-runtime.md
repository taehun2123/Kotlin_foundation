# 레슨 04. 네이티브 실행과 JVM 실행

> **요약** (기준일 2026-11-29)
>
> - C++ 소스는 clang이 CPU 명령으로 된 실행 파일로 컴파일하고, Kotlin 소스는 kotlinc가 JVM 바이트코드 클래스 파일로 컴파일한 뒤 실행 시점에 JVM이 해석과 JIT 컴파일을 수행
> - 출력 1줄 프로그램(hello)의 시작 시간은 C++ 3.0 ms, Kotlin 22.2 ms(7.4배), 최대 RSS는 1.9 MB, 40.5 MB(21.3배)
> - 같은 JVM에서 격자 BFS를 반복 실행하면 1회차 152.5 ms, 2회차 이후 106.8~119.1 ms(28회차 제외)이고, JIT를 끄면(`-Xint`) 1,911.5 ms
>
> | 항목 | C++17 | Kotlin (JVM) | 비교 기준 |
> | --- | --- | --- | --- |
> | 컴파일 결과 | Mach-O 64비트 실행 파일 (hello 35,912바이트) | 클래스 파일 (HelloKt.class 690바이트) | `file` 명령 출력 |
> | 실행에 필요한 파일 | 실행 파일 1개 | 클래스 파일, JVM, kotlin-stdlib (1,853,315바이트) | `Benchmark.kt` 출력 |
> | hello 시작 시간 | 3.0 ms (2.9~4.2) | 22.2 ms (21.7~23.6) | 프로세스 10회 중앙값, 3회 실행 |
> | hello 최대 RSS | 1.9 MB | 40.5 MB (40.4~40.5) | `/usr/bin/time -l` |
> | 반복 실행 시간 변화 | 해당 없음 | 1회차 152.5 ms, 30회차 109.1 ms | gridbfs 2,000 × 2,000, 3회 실행 중앙값 |
>
> **다음 작업**: 그림의 두 경로에서 실행 중 컴파일 단계가 있는 경로를 고르고, 4절의 hello RSS 차이 38.6 MB가 어느 단계에서 생기는지 표시하십시오.

![C++ 네이티브 컴파일 경로와 Kotlin JVM 실행 경로, 측정값](../images/04-compile-and-runtime.svg)

## 1. 컴파일 결과: 네이티브 실행 파일과 JVM 바이트코드

**1-1. C++ 컴파일 결과는 OS가 직접 실행하는 실행 파일이고, Kotlin 컴파일 결과는 JVM이 실행하는 클래스 파일입니다.** 두 파일의 형식은 `file` 명령과 테스트로 확인했습니다. [`binary_test.cpp`](../src/test/cpp/lesson04/binary_test.cpp)는 자기 실행 파일의 앞 4바이트가 Mach-O 또는 ELF 형식인지 검사하고, [`RuntimeTest.kt`](../src/test/kotlin/lesson04/RuntimeTest.kt)는 클래스 파일의 앞 4바이트가 `CAFEBABE`인지 검사합니다.

```text
build/benchmark/hello:                            Mach-O 64-bit executable arm64
build/classes/kotlin/main/lesson04/HelloKt.class: compiled Java class data, version 61.0
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 컴파일 명령 | `c++ -std=c++17 -O2` | Gradle `compileKotlin` (kotlinc) |
| 결과 형식 | Mach-O (macOS), ELF (Linux) | JVM 클래스 파일, 버전 61.0 (JDK 17 대상) |
| 실행 명령 | `./hello` | `java -cp <클래스 경로> lesson04.HelloKt` |
| 다른 OS, CPU에서 실행 | 다시 컴파일 | 같은 클래스 파일을 각 OS의 JVM으로 실행 |

**1-2. clang `-O2`는 `sumTo`의 반복문을 컴파일 시점에 계산식으로 바꾸고, kotlinc는 반복문을 바이트코드 반복으로 유지합니다.** 아래는 같은 함수의 컴파일 결과입니다. C++ 결과에는 곱셈 `umull`과 시프트 `lsr`이 있고 반복용 역방향 분기가 없습니다. Kotlin 결과에는 `goto 9`로 돌아가는 반복이 있습니다.

```bash
c++ -std=c++17 -O2 -S -o - src/main/cpp/lesson04/sum_to.cpp
```

```text
__Z5sumToi:
	subs	w8, w0, #1
	b.lt	LBB0_2
	sub	w9, w0, #2
	umull	x9, w8, w9
	lsr	x9, x9, #1
	add	x8, x9, w8, uxtw #1
	add	x0, x8, #1
	ret
LBB0_2:
	mov	x0, #0
	ret
```

```bash
javap -c -cp build/classes/kotlin/main lesson04.SumToKt
```

```text
public static final long sumTo(int);
  Code:
     0: lconst_0
     1: lstore_1
     2: iconst_1
     3: istore_3
     4: iload_3
     5: iload_0
     6: if_icmpgt     25
     9: lload_1
    10: iload_3
    11: i2l
    12: ladd
    13: lstore_1
    14: iload_3
    15: iload_0
    16: if_icmpeq     25
    19: iinc          3, 1
    22: goto          9
    25: lload_1
    26: lreturn
```

**1-3. JVM 바이트코드의 최적화는 실행 시점 JIT 컴파일러가 담당합니다.** C++은 실행 전에 최적화를 마치므로 실행 중 컴파일 비용이 없습니다. JVM은 실행 중에 자주 호출되는 메서드를 골라 CPU 명령으로 컴파일하므로 같은 코드도 실행 초반과 후반의 시간이 다릅니다.

## 2. JIT와 예열: 반복 실행 시간 감소

**2-1. JVM은 바이트코드를 인터프리터로 실행하다가 반복 실행되는 메서드를 JIT 컴파일합니다.** 출력 1줄 프로그램도 JIT 컴파일이 발생합니다. `java -XX:+PrintCompilation`으로 hello를 2회 실행했고 `java.lang.String::hashCode` 등 7~8개 메서드의 컴파일 기록이 출력되었습니다.

```text
     12    4       3       java.lang.String::hashCode (60 bytes)
```

**2-2. 같은 JVM에서 gridbfs를 30회 반복 실행하면 1회차가 가장 느리고 2회차부터 106.8~119.1 ms 범위입니다(28회차 제외).** 측정은 새 JVM 1개에서 `main`을 30회 연속 호출한 회차별 시간이고, 벤치마크를 3회 실행했습니다. JIT를 끈 `-Xint`는 5회 호출의 중앙값입니다.

| 회차 | 1회 실행 | 2회 실행 | 3회 실행 | 중앙값 |
| --- | --- | --- | --- | --- |
| 1회차 | 152.2 ms | 152.5 ms | 158.2 ms | 152.5 ms |
| 2회차 | 109.5 ms | 108.5 ms | 116.5 ms | 109.5 ms |
| 10회차 | 111.9 ms | 111.0 ms | 113.7 ms | 111.9 ms |
| 30회차 | 107.8 ms | 109.1 ms | 112.2 ms | 109.1 ms |
| `-Xint` (5회 중앙값) | 1,865.5 ms | 1,911.5 ms | 2,085.9 ms | 1,911.5 ms |

**2-3. 3회 실행 모두 28회차가 140.0~149.3 ms로 같은 실행의 30회차보다 32.2~37.2 ms 길었습니다.** 원인은 확인하지 않았습니다. `-Xlog:gc`로 GC 실행 회차를 확인하는 작업은 10절 연습 과제입니다.

**2-4. 코딩 테스트 채점은 프로그램을 1회 실행하므로 Kotlin 풀이는 1회차 조건에 JVM 시작 시간이 더해집니다.** Spring 서버는 프로세스 1개가 같은 코드를 계속 실행하므로 요청 처리 시간은 예열 후 조건에 가깝습니다.

## 3. 시작 시간: JVM 시작과 클래스 로드

**3-1. hello 시작 시간은 C++ 3.0 ms, Kotlin 22.2 ms입니다.** 시간은 프로세스 시작부터 종료까지이고 10회 중앙값입니다. 벤치마크 3회 실행 결과는 아래와 같습니다.

| 언어 | 1회 실행 | 2회 실행 | 3회 실행 | 중앙값 |
| --- | --- | --- | --- | --- |
| C++ | 3.0 ms | 4.2 ms | 2.9 ms | 3.0 ms |
| Kotlin | 21.7 ms | 22.2 ms | 23.6 ms | 22.2 ms |

**3-2. Kotlin hello 실행 중 JVM은 클래스 408개를 로드하고 kotlin-stdlib 클래스는 로드하지 않습니다.** 클래스 수는 `java -Xlog:class+load`로 확인했습니다. Kotlin `println`은 inline 함수이므로 컴파일 결과가 `System.out.println` 직접 호출입니다(`javap -c lesson04.HelloKt`의 `getstatic java/lang/System.out`). JVM 시작 시간의 대부분은 Kotlin 코드가 아니라 JVM 자체의 초기화와 JDK 클래스 로드입니다.

## 4. 메모리 사용량: 최대 RSS

**4-1. 최대 RSS(maximum resident set size)는 프로세스가 실행 중 사용한 물리 메모리의 최댓값입니다.** macOS `/usr/bin/time -l`의 `maximum resident set size` 줄(바이트 단위)을 사용했습니다. hello의 최대 RSS는 C++ 1.9 MB, Kotlin 40.5 MB이고 3회 실행의 차이는 0.1 MB 이하입니다.

**4-2. JVM의 RSS에는 힙 외에 JVM 실행 코드, 로드한 클래스 정보, JIT 컴파일 결과, GC 관리 정보가 포함됩니다.** 이 기기의 JDK 17 기본값은 G1 GC, 초기 힙 384 MiB(402,653,184바이트), 최대 힙 6 GiB(6,442,450,944바이트, 물리 메모리 24 GiB의 1/4)입니다. 기본값은 `java -XX:+PrintFlagsFinal -version`으로 확인했습니다. 최대 힙을 제한하면 GC가 더 자주 실행되고 RSS가 감소합니다. 레슨 05의 prefixsum에서 `-Xmx64m`을 지정하면 최대 RSS가 218.3 MB에서 112.0 MB로 감소했습니다.

| 프로그램 | C++ 최대 RSS | Kotlin 최대 RSS | 비율 |
| --- | --- | --- | --- |
| hello | 1.9 MB | 40.5 MB | 21.3배 |
| prefixsum (레슨 05, C++ scanf) | 9.9 MB | 218.3 MB | 22.1배 |
| gridbfs (레슨 05, C++ scanf) | 22.6 MB | 94.8 MB | 4.2배 |
| sortsearch (레슨 05, C++ scanf) | 5.9 MB | 179.7 MB | 30.5배 |

**4-3. 메모리 제한이 작은 문제에서는 JVM 기본 사용량이 제한의 일부를 차지합니다.** 메모리 제한 128 MB 문제에서 hello 수준의 JVM 사용량 40.5 MB는 제한의 31.6%입니다.

## 5. C++과 Kotlin 코드 비교: 1부터 n까지의 합

**5-1. 소스는 같은 반복문이고 컴파일 결과가 다릅니다.** C++은 [`sum_to.cpp`](../src/main/cpp/lesson04/sum_to.cpp), Kotlin은 [`SumTo.kt`](../src/main/kotlin/lesson04/SumTo.kt)입니다.

```cpp
long long sumTo(int n) {
    long long sum = 0;
    for (int i = 1; i <= n; i++) sum += i;
    return sum;
}
```

```kotlin
fun sumTo(n: Int): Long {
    var sum = 0L
    for (i in 1..n) sum += i
    return sum
}
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 컴파일 결과 반복 구조 | 없음, 계산식 명령 10개 | `goto 9` 반복, 바이트코드 명령 19개 |
| 최적화 시점 | 컴파일 시점 (`-O2`) | 실행 시점 (JIT) |
| `sumTo(100000)` | 5000050000 | 5000050000 |
| 결과 확인 | `binary_test.cpp` | `RuntimeTest.kt` |

## 6. 측정 방법: benchmark 태스크

**6-1. 시작 시간, RSS, 예열 곡선은 Gradle `benchmark` 태스크로 측정합니다.** 측정 코드는 [`Benchmark.kt`](../src/main/kotlin/lab/Benchmark.kt)의 `startup()`, `warmupCurve()`이고 측정 조건은 [레슨 05의 5절](05-performance-lab.md#5-측정-조건-기기-os-컴파일러-jdk-입력-반복)에 있습니다. 측정값은 기기 부하에 따라 달라지므로 테스트 단정문에 사용하지 않습니다.

```bash
./gradlew :stage-05-cpp-vs-kotlin:benchmark
```

## 7. 예제 코드와 테스트

| 파일 | 내용 |
| --- | --- |
| [`lesson04/hello.cpp`](../src/main/cpp/lesson04/hello.cpp), [`lesson04/Hello.kt`](../src/main/kotlin/lesson04/Hello.kt) | 시작 시간, RSS 측정용 출력 1줄 프로그램 |
| [`lesson04/sum_to.cpp`](../src/main/cpp/lesson04/sum_to.cpp), [`lesson04/SumTo.kt`](../src/main/kotlin/lesson04/SumTo.kt) | 컴파일 결과 비교용 함수 |
| [`lesson04/binary_test.cpp`](../src/test/cpp/lesson04/binary_test.cpp) | 실행 파일 형식, `sumTo` 결과 |
| [`lesson04/RuntimeTest.kt`](../src/test/kotlin/lesson04/RuntimeTest.kt) | 클래스 파일 형식, `kotlin.Metadata` 어노테이션, `sumTo`, hello 출력 테스트 3개 |
| [`lesson04.hello/1.in`](../src/test/resources/judge/lesson04.hello/1.in) | C++ hello 채점 케이스 1개 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lesson04.RuntimeTest"
```

## 8. 퀴즈

**Q1.** hello의 시작 시간과 최대 RSS는 C++과 Kotlin에서 각각 몇 배 차이입니까?

<details><summary>정답</summary>

시작 시간은 22.2 ms / 3.0 ms = 7.4배, 최대 RSS는 40.5 MB / 1.9 MB = 21.3배입니다. 이 퀴즈의 정답은 측정값이므로 테스트가 아니라 `benchmark` 태스크 출력으로 확인하십시오.

</details>

**Q2.** 같은 JVM에서 gridbfs의 1회차가 2회차보다 긴 이유는 무엇이고, `-Xint` 조건은 어떤 결과입니까?

<details><summary>정답</summary>

1회차에는 클래스 로드, 인터프리터 실행, JIT 컴파일 시간이 포함됩니다. 2회차부터는 JIT 컴파일 결과를 사용합니다. `-Xint`는 JIT 컴파일 없이 인터프리터로만 실행하므로 3회 실행의 15회 호출 모두 1,850.1~2,098.9 ms이고, 중앙값 1,911.5 ms는 기본 JIT 30회차(109.1 ms)의 17.5배입니다.

</details>

**Q3.** `sumTo`의 C++ `-O2` 어셈블리에는 반복 분기가 없고 Kotlin 바이트코드에는 `goto 9`가 있는 이유는 무엇입니까?

<details><summary>정답</summary>

clang은 컴파일 시점에 반복문의 결과를 계산식 n(n + 1) / 2 형태의 곱셈, 시프트 명령으로 바꿉니다. kotlinc는 소스의 반복문을 바이트코드 반복으로 유지하고, 최적화는 실행 시점의 JIT 컴파일러가 담당합니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| JVM 코드를 1회 실행한 시간으로 성능 판단 | gridbfs 1회차 152.5 ms, 30회차 109.1 ms 차이 무시 | 예열 후 여러 회 측정의 중앙값 |
| Kotlin 프로세스 시간과 C++ 함수 내부 시간 비교 | JVM 시작 22.2 ms 포함 여부 불일치 | 측정 구간을 두 언어에 같게 지정 |
| RSS를 힙 사용량으로 해석 | `-Xmx64m` gridbfs RSS 95.3 MB (64 MB 초과) | 힙 외 JVM 메모리 포함 여부 표기 |
| 측정 시간을 테스트 단정문에 사용 | 기기 부하에 따라 테스트 실패 | 측정은 `benchmark` 태스크로 분리 |
| macOS 측정값을 채점 서버 값으로 간주 | OS, 표준 라이브러리, JDK 차이 미반영 | 측정 조건 표 기록, 대상 환경에서 재측정 |

## 10. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| 예열 곡선 28회차 원인 확인 | `java -Xlog:gc -cp <클래스 경로> lab.BenchmarkKt curve build/benchmark/gridbfs.in 30` 실행 | `benchmark` 태스크가 생성한 `gridbfs.in` | GC 로그 줄 수와 느린 회차 기록 |
| JIT 단계 제한 측정 | `-XX:TieredStopAtLevel=1`로 같은 곡선 측정 | 같은 입력 | 1회차, 30회차 시간을 2-2절 표 형식으로 기록 |
| C++ 최적화 단계 비교 | `sum_to.cpp`를 `-O0`, `-O2`로 각각 `-S` 컴파일 | `sum_to.cpp` | `-O0` 결과의 반복 분기 위치 표시 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `benchmark` 태스크 1회 실행, 2절, 3절 표에 본인 기기 측정값 추가 | 2027-03-18 | 학습자 |
| [레슨 05. 같은 알고리즘 성능 비교 실습](05-performance-lab.md) | 2027-03-19 | 학습자 |
