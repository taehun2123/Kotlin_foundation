# 3단계 알고리즘 II: 정렬, DP, 그리디, 수학, 탐색 기법

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 실전 알고리즘 0x0E~0x15 8강과 부록 A~C 3편, 풀이 언어 C++17
> - 핵심 패턴: 직접 구현한 정렬, DP 테이블, 정렬 후 그리디, lower bound, 투 포인터, 해시 집계
> - 풀이 방식: 2단계와 같은 C++ 저장소 채점 후 BOJ 제출
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 8~12주차 (2027-01-18 ~ 02-21) | 20주 중 5주 |
> | 학습 시간 | 100시간 | 예상 소요 99.0시간, 여유 1.0시간 |
> | 문제 | 기본 132문제 (필수 88, 권장 44) | 응용 36문제는 선택 |
> | 레슨 | 11개, 그림 12개 | 강의 1편당 레슨 1개 |
> | 테스트 | 71개 통과 | 예제 채점 57, 템플릿 단위 테스트 13, 퀴즈 검증 1 |
>
> **다음 작업**: [레슨 01](lessons/01-0x0E-sort-1.md)을 읽고 `./gradlew :stage-03-algorithm-techniques:test`를 실행하십시오.

![3단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 11편, 기본 132문제

| 강의 | 레슨 | 주차 | 필수 | 권장 | 응용 | C++ 핵심 도구 |
| --- | --- | --- | --- | --- | --- | --- |
| [0x0E 정렬 I](https://blog.encrypted.gg/955) | [레슨 01](lessons/01-0x0E-sort-1.md) | 8 | 8 | 0 | 0 | 병합 정렬, 퀵 정렬 직접 구현, `sort` |
| [0x0F 정렬 II](https://blog.encrypted.gg/966) | [레슨 02](lessons/02-0x0F-sort-2.md) | 8 | 5 | 3 | 1 | 비교 함수, `stable_sort`, `tie`, 계수 정렬 |
| [부록 A 문자열 기초](https://blog.encrypted.gg/1081) | [레슨 03](lessons/03-appendix-a-string.md) | 8~9 | 9 | 7 | 0 | `s += c`, `substr(pos, len)`, `find`, `getline(cin >> ws, s)` |
| [부록 B 동적 배열](https://blog.encrypted.gg/1090) | [레슨 04](lessons/04-appendix-b-dynamic-array.md) | 8 | 0 | 0 | 0 | `vector` 용량 증가, `reserve`, `resize` |
| [0x10 다이나믹 프로그래밍](https://blog.encrypted.gg/974) | [레슨 05](lessons/05-0x10-dp.md) | 9~10 | 18 | 13 | 0 | `vector<long long>`, `vector<vector<int>>`, `min({...})` |
| [부록 C 비트마스킹](https://blog.encrypted.gg/1093) | [레슨 06](lessons/06-appendix-c-bitmask.md) | 10 | 5 | 0 | 2 | `<<`, `&`, `\|`, `^`, `__builtin_popcount` |
| [0x11 그리디](https://blog.encrypted.gg/975) | [레슨 07](lessons/07-0x11-greedy.md) | 10~11 | 9 | 4 | 4 | 비교 람다 함수 정렬, `priority_queue`, `greater<int>` |
| [0x12 수학](https://blog.encrypted.gg/983) | [레슨 08](lessons/08-0x12-math.md) | 11 | 13 | 11 | 15 | `std::gcd`, 체 `vector<bool>`, `(a % m + m) % m` |
| [0x13 이분탐색](https://blog.encrypted.gg/985) | [레슨 09](lessons/09-0x13-binary-search.md) | 12 | 12 | 3 | 6 | `lower_bound`, `upper_bound`, `unique`, `first_true` |
| [0x14 투 포인터](https://blog.encrypted.gg/1004) | [레슨 10](lessons/10-0x14-two-pointer.md) | 12 | 4 | 0 | 7 | 인덱스 2개 `int l`, `int r`, `long long` 구간 합 |
| [0x15 해시](https://blog.encrypted.gg/1009) | [레슨 11](lessons/11-0x15-hash.md) | 12 | 5 | 3 | 1 | `unordered_map`, `unordered_set`, `count`, `find`, `map` |

주: 0x0E는 추천 표시가 없어 기본 문제 8개를 모두 필수로 분류했습니다. 부록 B는 문제집이 없습니다.

## 2. 강의별 C++ 패턴: 구현 기준과 주의 사항

| 강의 | 핵심 패턴 | C++ 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x0E 정렬 I | 분할 정복 정렬 | 임시 `vector<int>` 1개를 참조로 전달하는 병합 정렬 | 재귀마다 새 배열 생성 시 할당 증가 |
| 0x0F 정렬 II | 비교 함수 정렬, 계수 정렬 | `if` 비교 또는 `tie(...) < tie(...)` | 비교 함수에 `<=` 사용 시 정의되지 않은 동작 |
| 부록 A 문자열 | 문자 단위 처리 | `s += c`, `c - 'a'`, `char(...)` 변환 | 반복문 안 `s = s + c`는 O(N^2) |
| 부록 B 동적 배열 | 용량 2배 증가 | 최종 크기를 알면 `reserve` | `reserve` 후 `v[i]` 접근은 정의되지 않은 동작 |
| 0x10 DP | 테이블 정의, 점화식, 초기값 | `vector<long long> d(n + 1)` | 나머지 연산 위치, 부호 있는 정수 오버플로 |
| 부록 C 비트마스킹 | 부분집합을 정수로 표현 | `for (int mask = 0; mask < (1 << n); mask++)` | `&`와 `!=` 우선순위, 31비트 이상은 `1LL << i` |
| 0x11 그리디 | 정렬 후 순서대로 선택 | (끝점, 시작점) `pair` 정렬 | 반례 확인 없이 제출 |
| 0x12 수학 | 소수, 최대공약수, 조합 | `i * i <= n`, `std::gcd`, `a / gcd * b` | 음수 나머지, 곱셈 오버플로 |
| 0x13 이분탐색 | 조건을 만족하는 경계 탐색 | `lower_bound(...) - v.begin()`, 반열린 구간 | `end()` 역참조, 정렬 전 호출 |
| 0x14 투 포인터 | 구간 양 끝 이동 O(N) | `for r` 안에서 `while l` 이동 | `l <= r` 조건 누락 시 범위 밖 읽기 |
| 0x15 해시 | 키 기반 평균 O(1) 조회 | `unordered_map`, `count`, `find` | `m[key]` 조회 시 키 추가, `pair` 키는 컴파일 오류 |

## 3. 풀이 작성 절차: 2단계와 같은 C++ 채점

**3-1. Gradle 모듈 `stage-03-algorithm-techniques`는 생성되어 있습니다.** 루트 `settings.gradle.kts`에 등록되어 있고 `src/test/kotlin/JudgeTest.kt`가 C++ 풀이 채점과 C++ 단위 테스트를 실행합니다.

**3-2. 문제마다 [2단계 README 3절](../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)의 순서로 작성합니다.** 모듈 이름만 `stage-03-algorithm-techniques`로 바꾸십시오.

```bash
./gradlew :stage-03-algorithm-techniques:test
```

**3-3. 레슨 예제는 `example` 경로, 학습자 풀이는 `boj` 경로를 사용합니다.** 사이트 [문제 현황](../problems.md)은 `boj.p<번호>` 채점 결과만 집계합니다. `src/main/cpp/boj/`는 학습자 전용 경로입니다.

| 종류 | 위치 | 개수 |
| --- | --- | --- |
| 학습자 BOJ 풀이 | `src/main/cpp/boj/p<번호>.cpp` | 풀이 시 추가 |
| 학습자 채점 케이스 | `src/test/resources/judge/boj.p<번호>/N.in`, `N.out` | 풀이 시 추가 |
| 템플릿 | `src/main/cpp/template/*.hpp` | 13개 |
| 템플릿 단위 테스트 | `src/test/cpp/template/*_test.cpp` | 13개 |
| 퀴즈, 흔한 실수 검증 | `src/test/cpp/quiz_test.cpp` | 1개 (레슨 11개 대상) |
| 레슨 예제 풀이 | `src/main/cpp/example/<주제>/<이름>.cpp` | 13문제 |
| 예제 채점 케이스 | `src/test/resources/judge/example.<주제>.<이름>/N.in`, `N.out` | 57개 |

**3-4. 템플릿은 `#include "template/<이름>.hpp"`로 포함합니다.** 채점기는 `-I src/main/cpp`를 전달합니다. BOJ 제출 파일은 단일 파일이어야 하므로 템플릿 함수를 풀이 파일에 복사한 뒤 제출하십시오.

## 4. 완료 조건

- [ ] 기본 132문제 저장소 채점 통과, BOJ 제출
- [ ] 템플릿 13개를 보지 않고 작성: `merge_sort`, `quick_sort`, `counting_sort`, `multi_key_sort`, `strings`, `dynamic_array`, `dp`, `bitmask`, `greedy`, `number_theory`, `binary_search`, `two_pointer`, `hash_count`
- [ ] 레슨 11개의 퀴즈 정답 확인
- [ ] DP 31문제의 테이블 정의와 점화식 기록

## 5. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 0x0E, 0x0F, 부록 A 필수, 부록 B 25문제 | 2027-01-24 | 학습자 |
| 부록 A 권장, 0x10 필수 25문제 | 2027-01-31 | 학습자 |
| 0x10 권장, 부록 C, 0x11 필수 27문제 | 2027-02-07 | 학습자 |
| 0x11 권장, 0x12 28문제 | 2027-02-14 | 학습자 |
| 0x13~0x15 27문제 | 2027-02-21 | 학습자 |
