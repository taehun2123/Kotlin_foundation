# 레슨 06. 컬렉션

> **요약** (기준일 2026-11-27)
>
> - `List`는 읽기 전용, `MutableList`는 변경 가능 인터페이스이고 기본은 읽기 전용
> - 알고리즘 풀이의 숫자 배열은 박싱이 없는 `IntArray`, `LongArray` 사용
> - 강좌의 C++ STL 코드는 4절 대응표로 Kotlin 컬렉션에 대응
>
> | 항목 | `IntArray(1_000_000)` | 비교 기준: `Array<Int>(1_000_000) { 0 }` |
> | --- | --- | --- |
> | 저장 형식 | int 값 연속 저장 | Integer 객체 참조 저장 |
> | 메모리 | 약 4MB | 약 4MB(참조) + 박싱 객체 |
> | 용도 | 알고리즘 풀이 기본 | 제네릭 함수에 전달할 때 |
>
> **다음 작업**: 그림의 체이닝 결과를 직접 계산한 뒤 `CollectionsTest`를 실행하십시오.

![컬렉션 함수 체이닝](../images/06-collection-pipeline.svg)

## 1. 읽기 전용과 가변: List와 MutableList

**1-1. `listOf`는 읽기 전용 `List`, `mutableListOf`는 변경 가능 `MutableList`를 만듭니다.** 함수 매개변수와 반환 타입은 `List`로 선언하고, 원소를 추가하는 지역 변수만 `MutableList`로 선언하십시오.

| 종류 | 읽기 전용 | 가변 | 실제 구현 (JVM) |
| --- | --- | --- | --- |
| 리스트 | `listOf(1, 2)` | `mutableListOf(1, 2)` | `ArrayList` |
| 집합 | `setOf(1, 2)` | `mutableSetOf(1, 2)` | `LinkedHashSet` (입력 순서 유지) |
| 맵 | `mapOf("a" to 1)` | `mutableMapOf("a" to 1)` | `LinkedHashMap` (입력 순서 유지) |

**1-2. `sorted()`는 새 리스트를 반환하고 `sort()`는 원본을 정렬합니다.** 그림의 함수 4개도 모두 새 리스트를 반환하므로 원본 `listOf(5, 3, 8, 1, 6)`은 그대로입니다.

## 2. 배열: IntArray와 2차원 배열

**2-1. 숫자 배열은 기본형 배열을 사용합니다.**

| 코드 | 결과 |
| --- | --- |
| `IntArray(5)` | `[0, 0, 0, 0, 0]` |
| `IntArray(5) { it * 2 }` | `[0, 2, 4, 6, 8]` |
| `intArrayOf(3, 1, 2)` | `[3, 1, 2]` |
| `LongArray(n)`, `BooleanArray(n)` | 0L, false로 초기화 |
| `Array(n) { IntArray(m) }` | n행 m열 2차원 배열 |
| `Array(n) { BooleanArray(m) }` | 방문 표시 배열 |

**2-2. 2차원 배열은 행마다 새 배열을 생성해야 합니다.** `val row = IntArray(3); Array(3) { row }`는 3개 행이 같은 배열을 참조하므로 한 칸을 바꾸면 3개 행이 함께 바뀝니다.

## 3. 컬렉션 함수: 변환, 필터, 집계, 정렬

**3-1. 반복문으로 작성하던 처리를 함수 1개로 작성합니다.**

| 분류 | 함수 | 예 | 결과 |
| --- | --- | --- | --- |
| 변환 | `map` | `listOf(1, 2).map { it * 10 }` | `[10, 20]` |
| 필터 | `filter` | `listOf(1, 2, 3).filter { it % 2 == 1 }` | `[1, 3]` |
| 집계 | `sum`, `count`, `max` | `listOf(4, 7).sum()` | 11 |
| 검색 | `indexOf`, `any`, `all` | `listOf(4, 7).indexOf(7)` | 1 |
| 정렬 | `sorted`, `sortedDescending`, `sortedBy` | `listOf(3, 1).sorted()` | `[1, 3]` |
| 그룹 | `groupBy`, `groupingBy().eachCount()` | `"aab".groupingBy { it }.eachCount()` | `{a=2, b=1}` |
| 분할 | `chunked`, `windowed` | `listOf(1, 2, 3, 4).chunked(2)` | `[[1, 2], [3, 4]]` |
| 결합 | `zip`, `joinToString` | `listOf(1, 2).joinToString(" ")` | `"1 2"` |

**3-2. 여러 기준 정렬은 `compareBy`와 `thenBy`로 작성합니다.** 예제 `ranking`은 점수 내림차순, 이름 오름차순입니다.

```kotlin
students.sortedWith(compareByDescending<Student> { it.score }.thenBy { it.name })
```

**3-3. 개수 세기는 `getOrDefault` 또는 `groupingBy`를 사용합니다.**

```kotlin
counts[key] = counts.getOrDefault(key, 0) + 1
val freq = words.groupingBy { it }.eachCount()
```

## 4. C++ STL 대응표: 강좌 코드 변환 기준

**4-1. 강좌의 C++ 코드를 Kotlin으로 옮길 때 아래 표를 사용하십시오.** Kotlin 표준 라이브러리에 없는 정렬 집합, 정렬 맵, 우선순위 큐는 Java 표준 라이브러리를 사용합니다.

| C++ | Kotlin | 주의 |
| --- | --- | --- |
| `int a[n]`, `vector<int>(n)` | `IntArray(n)` | 크기 고정 |
| `vector<int>` (push_back) | `mutableListOf<Int>()`, `add` | 박싱 발생 |
| `stack<int>` | `ArrayDeque<Int>`, `addLast`, `removeLast` | |
| `queue<int>` | `ArrayDeque<Int>`, `addLast`, `removeFirst` | |
| `deque<int>` | `ArrayDeque<Int>` | |
| `priority_queue<int>` | `java.util.PriorityQueue<Int>(compareByDescending { it })` | Java 기본은 최소 힙 |
| `set<int>` | `java.util.TreeSet<Int>` | 정렬 유지 |
| `unordered_set<int>` | `HashSet<Int>` | |
| `map<string, int>` | `java.util.TreeMap<String, Int>` | 키 정렬 유지 |
| `unordered_map<string, int>` | `HashMap<String, Int>` | |
| `pair<int, int>` | `Pair<Int, Int>`, `a to b` | |
| `sort(v.begin(), v.end())` | `arr.sort()` | |
| `reverse(v.begin(), v.end())` | `arr.reverse()` | |
| `fill(a, a + n, 0)` | `arr.fill(0)` | |
| `next_permutation` | 직접 구현 | 3단계에서 작성 |

## 5. 예제 코드: Collections.kt

**5-1. 예제는 [`lesson06/Collections.kt`](../src/main/kotlin/lesson06/Collections.kt)에 있습니다.** 테스트 [`CollectionsTest.kt`](../src/test/kotlin/lesson06/CollectionsTest.kt)는 그림의 체이닝 결과 `[30, 50]`과 원본 유지 여부를 검사합니다.

## 6. Java 비교: Stream과 컬렉션 함수

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 변환과 필터 | `list.stream().filter(...).map(...).toList()` | `list.filter { }.map { }` |
| 읽기 전용 리스트 | `List.of(1, 2)` (변경 시 실행 중 예외) | `listOf(1, 2)` (변경 함수 없음, 컴파일 오류) |
| 개수 세기 | `Collectors.groupingBy(..., counting())` | `groupingBy { }.eachCount()` |
| 배열 내용 비교 | `Arrays.equals(a, b)` | `a.contentEquals(b)` |

## 7. 퀴즈

**Q1.** `val list = mutableListOf(10, 20, 30); list.remove(1)` 실행 후 `list`의 내용은 무엇입니까?

<details><summary>정답</summary>

`[10, 20, 30]`입니다. `remove(1)`은 값 1을 찾아 삭제하는 함수이고 1이 없으므로 false를 반환합니다. 인덱스로 삭제하려면 `removeAt(1)`을 사용합니다.

</details>

**Q2.** `intArrayOf(1, 2) == intArrayOf(1, 2)`의 값은 무엇입니까?

<details><summary>정답</summary>

false입니다. 배열의 `==`는 참조를 비교합니다. 내용 비교는 `contentEquals`를 사용합니다. `listOf(1, 2) == listOf(1, 2)`는 true입니다.

</details>

**Q3.** `listOf(3, 1, 2).sortedDescending().first()`의 값은 무엇입니까?

<details><summary>정답</summary>

3입니다. `maxOrNull()`로도 같은 값을 구할 수 있고 정렬 비용(O(N log N))이 없습니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `MutableList<Int>.remove(i)`로 인덱스 삭제 | 값 i 삭제 시도 | `removeAt(i)` |
| `Array(n) { row }`로 2차원 배열 생성 | 모든 행이 같은 배열 공유 | `Array(n) { IntArray(m) }` |
| 정렬 결과를 받지 않고 `list.sorted()` 호출 | 원본 순서 유지 | `val s = list.sorted()` 또는 `sort()` |
| `PriorityQueue<Int>()`를 최대 힙으로 사용 | 최솟값부터 반환 | `compareByDescending { it }` |
| 큰 입력에 `List<Int>` 사용 | 박싱으로 메모리, 시간 증가 | `IntArray` |

## 9. BOJ 연습 문제: 0x02 문제집 6문제

| 문제 | 제목 | 사용할 함수 |
| --- | --- | --- |
| [2752](https://www.acmicpc.net/problem/2752) | 세수정렬 | `sorted()`, `joinToString(" ")` |
| [2576](https://www.acmicpc.net/problem/2576) | 홀수 | `filter`, `sum`, `minOrNull`, 빈 결과 처리 |
| [2587](https://www.acmicpc.net/problem/2587) | 대표값2 | `average()` 대신 정수 나눗셈, 정렬 후 가운데 원소 |
| [2562](https://www.acmicpc.net/problem/2562) | 최댓값 | `max()`, `indexOf()` + 1 |
| [2309](https://www.acmicpc.net/problem/2309) | 일곱 난쟁이 | 이중 `for`로 제외할 2명 선택, 라벨 break |
| [10804](https://www.acmicpc.net/problem/10804) | 카드 역배치 | `IntArray.reverse(fromIndex, toIndex)` |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 6문제 제출 | 2주차 | 학습자 |
| [레슨 07. 클래스와 객체](07-classes-and-objects.md) | 2주차 | 학습자 |
