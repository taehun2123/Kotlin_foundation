# 레슨 03. STL과 Kotlin 컬렉션

> **요약** (기준일 2026-11-29)
>
> - 2~4단계 STL 컨테이너는 모두 Kotlin, Java 컬렉션 대응이 있고, 기본 방향이 다른 항목은 `priority_queue`(최대 힙)와 `PriorityQueue`(최소 힙)
> - 순회 순서는 `std::map`과 `TreeMap`이 키 순서, Kotlin `mutableMapOf`는 삽입 순서, 해시 컨테이너는 구현에 따라 다름
> - `List<Int>` 원소는 `Integer` 객체이므로 정수 100만 개 기준 `IntArray`보다 힙 4.8배, 정렬 시간 3.0배
>
> | 항목 | C++17 STL | Kotlin | 비교 기준 |
> | --- | --- | --- | --- |
> | 우선순위 큐 기본 `top`, `peek` (3, 1, 2 삽입) | 3 (최대 힙) | 1 (최소 힙) | `quiz_test.cpp`, `QuizAnswersTest` |
> | 없는 키 조회 `m["x"]` | 기본값 삽입, 크기 1 | null 반환, 크기 0 | 조회 후 크기 |
> | 정수 100만 개 정렬 | 레슨 05 `sortsearch`에 포함 | `IntArray` 43.9 ms, `MutableList<Int>` 131.1 ms | 예열 3회 후 10회 중앙값, 3회 실행 중앙값 |
> | 정수 100만 개 힙 증가량 | 해당 없음, `vector<int>` 원소당 4바이트 (`sizeof(int)`) | `IntArray` 4.2 MB, `MutableList<Int>` 20.2 MB | GC 후 사용 힙 차이 |
> | 테스트 | `containers_test.cpp` (검사 함수 6개) | `CollectionsTest` 8개 | 같은 항목 검사 |
>
> **다음 작업**: 그림 위쪽의 메모리 배치에서 `List<Int>` 원소 1개가 사용하는 객체 수를 세십시오.

![vector, IntArray, List<Int> 메모리 배치와 우선순위 큐 기본 방향](../images/03-stl-vs-collections.svg)

## 1. 순차 컨테이너: vector와 IntArray, MutableList

**1-1. 크기가 고정된 정수 배열은 `IntArray`, 크기가 바뀌는 목록은 `MutableList`가 `vector`에 대응합니다.** `IntArray`는 `int` 값을 연속 저장하고, `MutableList<Int>`(구현 클래스 `ArrayList`)는 `Integer` 객체 참조를 연속 저장합니다.

| 동작 | C++17 `vector<int>` | Kotlin `IntArray` | Kotlin `MutableList<Int>` |
| --- | --- | --- | --- |
| 생성 | `vector<int> v(n);` | `IntArray(n)` | `MutableList(n) { 0 }` |
| 뒤에 추가 | `v.push_back(x);` | 불가 (크기 고정) | `list.add(x)` |
| 크기 | `v.size()` | `a.size` | `list.size` |
| 인덱스 접근 | `v[i]` 범위 검사 없음, `v.at(i)` 검사 | `a[i]` 범위 검사 | `list[i]` 범위 검사 |
| 범위 밖 접근 | `v[i]` 정의되지 않은 동작, `at` `std::out_of_range` | ArrayIndexOutOfBoundsException | IndexOutOfBoundsException |
| 2차원 | `vector<vector<int>> g(n, vector<int>(m));` | `Array(n) { IntArray(m) }` | `List(n) { MutableList(m) { 0 } }` |
| 덱 | `deque<int>` | 해당 없음 | `ArrayDeque<Int>` |

**1-2. C++ `vector<int>`의 원소는 메모리에 연속 저장됩니다.** `containers_test.cpp`의 `algorithms()`는 `&v[1] == &v[0] + 1`을 확인합니다. Kotlin `IntArray`의 JVM 클래스 이름은 `[I`(int 배열), `Array<Int>`는 `[Ljava.lang.Integer;`(Integer 참조 배열)입니다.

## 2. 연관 컨테이너: map과 TreeMap, unordered_map과 HashMap

**2-1. 키 순서가 필요하면 `std::map`, `std::set`에 `TreeMap`, `TreeSet`을 대응시킵니다.** 두 구현 모두 레드-블랙 트리이고 삽입, 삭제, 조회가 O(log N)입니다. Kotlin `mutableMapOf()`, `mutableSetOf()`의 구현은 `LinkedHashMap`, `LinkedHashSet`이고 순회 순서는 삽입 순서입니다.

| C++17 | Kotlin, Java | 순회 순서 |
| --- | --- | --- |
| `std::map<K, V>` | `TreeMap<K, V>`, `sortedMapOf()` | 키 오름차순 |
| `std::set<T>` | `TreeSet<T>`, `sortedSetOf()` | 원소 오름차순 |
| `std::unordered_map<K, V>` | `HashMap<K, V>` | 구현에 따라 다름 |
| `std::unordered_set<T>` | `HashSet<T>` | 구현에 따라 다름 |
| 해당 없음 | `mutableMapOf()` (`LinkedHashMap`) | 삽입 순서 |
| `std::multiset<T>` | `TreeMap<T, Int>` 개수 저장 | 키 오름차순 |

**2-2. 없는 키 조회의 동작이 다릅니다.** C++ `m["x"]`는 기본값 0을 삽입하고, Kotlin `m["x"]`는 null을 반환하며 삽입하지 않습니다.

| 동작 | C++17 `std::map` | Kotlin `MutableMap` |
| --- | --- | --- |
| 조회, 없으면 삽입 | `m[key]` | `m.getOrPut(key) { 0 }` |
| 조회만 | `m.find(key) != m.end()`, `m.count(key)` | `m[key]` (없으면 null), `key in m` |
| 개수 증가 | `m[w]++;` | `m[w] = (m[w] ?: 0) + 1`, `m.merge(w, 1, Int::plus)` |
| 이웃 키 | `lower_bound(x)`, `upper_bound(x)`, `prev(it)` | `ceilingKey(x)`, `higherKey(x)`, `lowerKey(x)`, `floorKey(x)` |

**2-3. `set`의 이웃 원소 조회는 반복자 대신 null 반환 함수로 대응합니다.** [`containers.hpp`](../src/main/cpp/lesson03/containers.hpp)의 `neighbors`와 [`Collections.kt`](../src/main/kotlin/lesson03/Collections.kt)의 `neighbors`는 `{10, 20, 30}`, x = 25에서 (20, 30)을 반환합니다.

| 의미 | C++17 `std::set` | Kotlin `TreeSet` |
| --- | --- | --- |
| x 이상 최소 | `*s.lower_bound(x)`, `end()` 검사 | `s.ceiling(x)`, 없으면 null |
| x 초과 최소 | `*s.upper_bound(x)` | `s.higher(x)` |
| x 미만 최대 | `*prev(s.lower_bound(x))`, `begin()` 검사 | `s.lower(x)` |
| x 이하 최대 | `*prev(s.upper_bound(x))` | `s.floor(x)` |

## 3. 우선순위 큐: C++ 최대 힙, Kotlin 최소 힙

**3-1. `std::priority_queue`의 기본 비교자 `less<int>`를 사용하면 `top()`은 가장 큰 값을 반환합니다.** `java.util.PriorityQueue`의 기본 비교 순서에서 `peek()`은 가장 작은 값을 반환합니다. 3, 1, 2를 넣은 뒤 C++ `top()`은 3, Kotlin `peek()`은 1입니다.

| 목적 | C++17 | Kotlin |
| --- | --- | --- |
| 최대 힙 | `priority_queue<int> pq;` | `PriorityQueue<Int>(reverseOrder())` |
| 최소 힙 | `priority_queue<int, vector<int>, greater<int>> pq;` | `PriorityQueue<Int>()` |
| 다익스트라 원소 | `pair<long long, int>`, `greater<>` | `PriorityQueue(compareBy<LongArray> { it[0] })` |
| 조회와 삭제 | `top()`, `pop()` 반환 `void` | `peek()`, `poll()` 원소 반환 |

## 4. 반복자와 인덱스: erase-remove와 removeAll

**4-1. C++ `remove`는 원소를 삭제하지 않고 남길 원소를 앞으로 이동한 뒤 새 끝 반복자를 반환합니다.** `{1, 2, 1, 3}`에 `remove(v.begin(), v.end(), 1)`을 실행하면 크기는 4 그대로이고 새 끝 위치는 2입니다. 실제 삭제는 `erase`가 수행합니다. Kotlin은 `removeAll { it == x }` 1회 호출입니다.

**4-2. `unique`는 인접한 중복만 제거합니다.** `{1, 1, 2, 1}`에 `unique` 후 `erase`를 실행하면 `{1, 2, 1}`입니다. 전체 중복 제거는 `sort` 후 `unique`이고, Kotlin `distinct()`는 인접 여부와 무관하게 `[1, 2]`를 반환합니다.

| 동작 | C++17 | Kotlin |
| --- | --- | --- |
| 값 삭제 | `v.erase(remove(v.begin(), v.end(), x), v.end());` | `list.removeAll { it == x }` |
| 조건 삭제 | `v.erase(remove_if(...), v.end());` | `list.removeAll { cond }` |
| 정렬 후 중복 제거 | `sort`, `unique`, `erase` 3단계 | `distinct().sorted()`, `toSortedSet()` |
| 순회 중 삭제 | `it = v.erase(it);` | `iterator.remove()`, `removeAll` |
| 구간 지정 | 반복자 쌍 `[first, last)` | 인덱스 범위, `subList(from, to)` |

## 5. algorithm 함수와 컬렉션 함수

**5-1. `algorithm` 헤더 함수는 반복자 쌍을 받고, Kotlin 컬렉션 함수는 수신 객체에서 호출합니다.** `accumulate`의 결과 타입은 세 번째 인자(초기값)의 타입입니다. `double` 원소 `{0.5, 0.5}`에 초기값 `0`을 전달하면 `int`로 누적하여 0을 반환합니다.

| 동작 | C++17 | Kotlin |
| --- | --- | --- |
| 정렬 | `sort(v.begin(), v.end());` | `a.sort()`, `list.sorted()` (새 리스트) |
| 내림차순 | `sort(v.rbegin(), v.rend());` | `sortDescending()`, `sortedDescending()` |
| 기준 정렬 | `sort(..., [](auto& a, auto& b) { return a.second < b.second; });` | `sortedBy { it.second }` |
| 합계 | `accumulate(v.begin(), v.end(), 0LL)` | `sum()`, `sumOf { it.toLong() }` |
| 개수 | `count_if(..., pred)` | `count { pred }` |
| 최댓값 | `*max_element(...)` | `max()`, 빈 목록은 `maxOrNull()` |
| 뒤집기 | `reverse(v.begin(), v.end());` | `reverse()`, `reversed()` |
| 이분 탐색 | `lower_bound`, `upper_bound` | `binarySearch` (중복 시 위치 미지정, 없으면 `-(삽입 위치) - 1`) |
| 순열 | `next_permutation` | 없음, 직접 구현 |

**5-2. Kotlin `binarySearch`는 C++ `lower_bound`를 대체하지 않습니다.** 중복 원소가 있으면 어느 위치를 반환할지 정해져 있지 않고, 없는 값은 음수를 반환합니다. `listOf(10, 20, 30).binarySearch(25)`는 -3입니다. 개수 세기에는 레슨 05 `sortsearch`의 직접 작성한 `lowerBound`를 사용합니다.

## 6. 박싱 비용: List Int는 Integer 객체 참조 목록

**6-1. `List<Int>`, `MutableList<Int>`, `ArrayDeque<Int>`, `PriorityQueue<Int>`는 원소를 `Integer` 객체로 저장합니다.** 기본 타입 값을 객체로 감싸는 변환을 박싱이라고 합니다. `CollectionsTest`에서 `1.javaClass.name`은 `int`, `listOf(1)[0]`의 실행 시점 클래스는 `java.lang.Integer`입니다.

**6-2. 정수 100만 개 측정에서 `MutableList<Int>`는 `IntArray`보다 힙 사용량 4.8배, 정렬 시간 3.0배입니다.** 측정은 [`Benchmark.kt`](../src/main/kotlin/lab/Benchmark.kt)의 `boxing()`이고 조건은 레슨 05의 측정 조건 표와 같습니다. 벤치마크를 3회 실행했고 표의 정렬 시간은 3회 결과의 중앙값입니다. 정렬 시간 범위는 `IntArray` 42.1~47.0 ms, `MutableList<Int>` 125.7~143.8 ms이고 힙 증가량은 3회 모두 같습니다. 힙 증가량은 GC 실행 후 사용 힙 차이이므로 근삿값입니다.

| 측정 | `IntArray` | `MutableList<Int>` | 비율 |
| --- | --- | --- | --- |
| 힙 증가량 | 4.2 MB | 20.2 MB | 4.8배 |
| 원소당 바이트 (힙 증가량 / 100만) | 4.2 | 20.2 | 4.8배 |
| 정렬 시간 (예열 3회 후 10회 중앙값) | 43.9 ms | 131.1 ms | 3.0배 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:benchmark
```

**6-3. C++ 컨테이너에는 박싱이 없습니다.** `vector<int>`, `priority_queue<int>`, `queue<pair<int, int>>`는 값을 직접 저장합니다. Kotlin에서 정수가 많은 코드는 `IntArray`, `LongArray`를 사용하고, 큐 원소는 레슨 05 `gridbfs`처럼 정수 1개로 인코딩하거나 배열 기반 큐를 직접 작성합니다.

## 7. C++과 Kotlin 코드 비교: 상위 K개 추출

**7-1. 두 코드는 `{3, 1, 4, 1, 5}`, k = 2에서 `{5, 4}`를 반환합니다.** C++은 [`containers.hpp`](../src/main/cpp/lesson03/containers.hpp), Kotlin은 [`Collections.kt`](../src/main/kotlin/lesson03/Collections.kt)의 `largestK`입니다.

```cpp
inline std::vector<int> largestK(const std::vector<int>& values, int k) {
    std::priority_queue<int> pq(values.begin(), values.end());
    std::vector<int> out;
    while (k-- > 0 && !pq.empty()) {
        out.push_back(pq.top());
        pq.pop();
    }
    return out;
}
```

```kotlin
fun largestK(values: List<Int>, k: Int): List<Int> {
    val pq = PriorityQueue<Int>(reverseOrder())
    pq.addAll(values)
    return List(minOf(k, pq.size)) { pq.poll() }
}
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 최대 힙 선언 | `priority_queue<int>` (기본) | `PriorityQueue<Int>(reverseOrder())` |
| 초기 원소 | 반복자 쌍 생성자 | `addAll` |
| 추출 | `top()` 후 `pop()` 2회 호출 | `poll()` 1회 호출 |
| 원소 저장 | `int` 값 | `Integer` 객체 참조 |

## 8. 예제 코드와 테스트

| 파일 | 내용 |
| --- | --- |
| [`lesson03/containers.hpp`](../src/main/cpp/lesson03/containers.hpp) | `map` 개수 세기, 최대 힙, 최소 힙, erase-remove, 정렬 후 중복 제거, `set` 이웃 값 |
| [`lesson03/Collections.kt`](../src/main/kotlin/lesson03/Collections.kt) | 같은 함수 6개의 Kotlin 버전 |
| [`lesson03/containers_test.cpp`](../src/test/cpp/lesson03/containers_test.cpp) | C++ 검사 함수 6개 |
| [`lesson03/CollectionsTest.kt`](../src/test/kotlin/lesson03/CollectionsTest.kt) | Kotlin 테스트 8개 |
| [`lab/Benchmark.kt`](../src/main/kotlin/lab/Benchmark.kt) | 6-2절 박싱 비용 측정 (`boxing()`) |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lesson03.CollectionsTest"
```

## 9. 퀴즈

**Q1.** 3, 1, 2를 넣은 C++ `priority_queue<int>`의 `top()`과 Kotlin `PriorityQueue<Int>`의 `peek()`은 무엇입니까?

<details><summary>정답</summary>

C++은 3, Kotlin은 1입니다. C++ 기본은 최대 힙, Java `PriorityQueue` 기본은 최소 힙입니다. 2~4단계 C++ 풀이를 Kotlin으로 옮길 때 최대 힙은 `reverseOrder()`를 지정하십시오.

</details>

**Q2.** 빈 `std::map<std::string, int> m`에서 `if (m["a"] == 0) {}`를 실행한 뒤 `m.size()`와, 빈 Kotlin `mutableMapOf<String, Int>()`에서 `m["a"]` 조회 후 `m.size`는 무엇입니까?

<details><summary>정답</summary>

C++은 1, Kotlin은 0입니다. C++ `operator[]`는 없는 키를 기본값으로 삽입합니다. 삽입 없이 검사하려면 `m.count("a")` 또는 `m.find("a") != m.end()`를 사용하십시오.

</details>

**Q3.** `{1, 1, 2, 1}`에 C++ `v.erase(unique(v.begin(), v.end()), v.end())`를 실행한 결과와 Kotlin `listOf(1, 1, 2, 1).distinct()`의 결과는 무엇입니까?

<details><summary>정답</summary>

C++은 `{1, 2, 1}`, Kotlin은 `[1, 2]`입니다. `unique`는 인접 중복만 제거하므로 전체 중복 제거 전에 `sort`가 필요합니다.

</details>

## 10. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| Kotlin `PriorityQueue<Int>()`를 최대 힙으로 사용 | 가장 작은 값 추출 | `PriorityQueue<Int>(reverseOrder())` |
| `remove` 후 `erase` 누락 | 크기 변경 없음 (`{1, 2, 1, 3}`에서 크기 4) | `v.erase(remove(...), v.end())` |
| `accumulate(v.begin(), v.end(), 0)`로 `long long`, `double` 합계 | 초기값 타입 `int`로 누적 (`{0.5, 0.5}` → 0) | `0LL`, `0.0` |
| `mutableMapOf` 결과를 키 순서로 출력 | 삽입 순서 출력 | `TreeMap`, `toSortedMap()` |
| 중복 원소에 `binarySearch`로 첫 위치 계산 | 위치 미지정 | 직접 작성한 `lowerBound` |
| 정수 100만 개를 `MutableList<Int>`에 저장 | 힙 20.2 MB, `IntArray`의 4.8배 | `IntArray` |
| `List<Int>` 합계를 `sum()`으로 계산 | `Int` 범위 초과 시 순환 (20억 + 20억 → -294967296) | `sumOf { it.toLong() }` |

## 11. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| `wordCounts`를 개수 내림차순, 같은 개수는 사전순으로 변경 | C++ `sort` 비교 람다, Kotlin `sortedWith(compareBy(...))` | `["b", "a", "b", "c", "a"]` | `[(a, 2), (b, 2), (c, 1)]` |
| `multiset<int>` 대응 Kotlin 구조 작성 | `TreeMap<Int, Int>` 개수 저장, 1개 삭제 함수 | 5, 5, 3 삽입 후 5 삭제 1회 | 남은 원소 `[3, 5]` |
| 배열 기반 정수 큐 작성 | `IntArray` 버퍼와 앞, 뒤 인덱스, 박싱 없음 | 1, 2, 3 삽입 후 추출 3회 | 1, 2, 3 |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 3개 작성, `containers_test.cpp`, `CollectionsTest.kt`에 테스트 추가 | 2027-03-17 | 학습자 |
| [레슨 04. 네이티브 실행과 JVM 실행](04-compile-and-runtime.md) | 2027-03-18 | 학습자 |
