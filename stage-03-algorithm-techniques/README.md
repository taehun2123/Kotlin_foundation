# 3단계 알고리즘 II: 정렬, DP, 그리디, 수학, 탐색 기법

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 실전 알고리즘 0x0E~0x15 8강과 부록 A~C 3편
> - 핵심 패턴: 직접 구현한 정렬, DP 테이블, 정렬 후 그리디, lower bound, 투 포인터, 해시 집계
> - 풀이 방식: 2단계와 같은 저장소 채점 후 BOJ 제출
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 8~12주차 (2027-01-18 ~ 02-21) | 20주 중 5주 |
> | 학습 시간 | 100시간 | 예상 소요 99.0시간, 여유 1.0시간 |
> | 문제 | 기본 132문제 (필수 88, 권장 44) | 응용 36문제는 선택 |
> | 상태 | 목차, 그림 작성 | 강의별 레슨 문서는 8주차 시작 전 작성 |
>
> **다음 작업**: 2단계 모듈 생성 절차와 같은 방식으로 `stage-03-algorithm-techniques` 모듈을 추가하십시오.

![3단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 11편, 기본 132문제

| 강의 | 주차 | 필수 | 권장 | 응용 | Kotlin 핵심 도구 |
| --- | --- | --- | --- | --- | --- |
| [0x0E 정렬 I](https://blog.encrypted.gg/955) | 8 | 8 | 0 | 0 | 병합 정렬, 퀵 정렬 직접 구현 |
| [0x0F 정렬 II](https://blog.encrypted.gg/966) | 8 | 5 | 3 | 1 | `sort()`, `sortWith(compareBy(...))`, 계수 정렬 |
| [부록 A 문자열 기초](https://blog.encrypted.gg/1081) | 8~9 | 9 | 7 | 0 | `StringBuilder`, `toCharArray()`, `Char.code` |
| [부록 B 동적 배열](https://blog.encrypted.gg/1090) | 8 | 0 | 0 | 0 | `ArrayList` 용량 증가, 분할 상환 O(1) |
| [0x10 다이나믹 프로그래밍](https://blog.encrypted.gg/974) | 9~10 | 18 | 13 | 0 | `LongArray`, `Array(n) { IntArray(m) }` |
| [부록 C 비트마스킹](https://blog.encrypted.gg/1093) | 10 | 5 | 0 | 2 | `shl`, `and`, `or`, `xor`, `countOneBits()` |
| [0x11 그리디](https://blog.encrypted.gg/975) | 10~11 | 9 | 4 | 4 | `sortedBy`, 정렬 기준 증명 |
| [0x12 수학](https://blog.encrypted.gg/983) | 11 | 13 | 11 | 15 | `tailrec gcd`, 에라토스테네스의 체 `BooleanArray`, `mod` |
| [0x13 이분탐색](https://blog.encrypted.gg/985) | 12 | 12 | 3 | 6 | `binarySearch`, 직접 구현한 `lowerBound` |
| [0x14 투 포인터](https://blog.encrypted.gg/1004) | 12 | 4 | 0 | 7 | 인덱스 2개 `var l`, `var r` |
| [0x15 해시](https://blog.encrypted.gg/1009) | 12 | 5 | 3 | 1 | `HashMap`, `HashSet`, `getOrPut` |

주: 0x0E는 추천 표시가 없어 기본 문제 8개를 모두 필수로 분류했습니다. 부록 B는 문제집이 없습니다.

## 2. 강의별 Kotlin 패턴: 구현 기준과 주의 사항

| 강의 | 핵심 패턴 | Kotlin 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x0E 정렬 I | 분할 정복 정렬 | 임시 배열 `IntArray` 재사용 병합 정렬 | 재귀마다 새 배열 생성 시 메모리 증가 |
| 0x0F 정렬 II | 비교 함수 정렬, 계수 정렬 | `sortedWith(compareBy({ it.a }, { -it.b }))` | 비교 함수에 `a - b` 뺄셈 사용 시 오버플로 |
| 부록 A 문자열 | 문자 단위 처리 | `StringBuilder.append`, `reverse()` | 반복문 안 `String +=`는 매번 새 문자열 |
| 부록 B 동적 배열 | 용량 2배 증가 | `ArrayList` 내부 동작 확인 | 크기를 알면 `IntArray(n)` 우선 |
| 0x10 DP | 테이블 정의, 점화식, 초기값 | `val d = LongArray(n + 1)` | 나머지 연산 위치, 오버플로 |
| 부록 C 비트마스킹 | 부분집합을 정수로 표현 | `for (mask in 0..<(1 shl n))` | `shl` 31 이상은 Long 필요 |
| 0x11 그리디 | 정렬 후 순서대로 선택 | `sortedWith(compareBy({ it.end }, { it.start }))` | 반례 확인 없이 제출 |
| 0x12 수학 | 소수, 최대공약수, 조합 | `tailrec fun gcd(a: Long, b: Long)` | 음수 나머지, 곱셈 오버플로 |
| 0x13 이분탐색 | 조건을 만족하는 경계 탐색 | `lowerBound(arr, x)` 직접 구현 | `binarySearch`는 중복 값의 첫 위치 미보장 |
| 0x14 투 포인터 | 구간 양 끝 이동 O(N) | `while (r < n)` 안에서 `l` 이동 | 포인터 증가 조건 누락 시 무한 반복 |
| 0x15 해시 | 키 기반 O(1) 조회 | `map.getOrPut(key) { mutableListOf() }` | 가변 객체를 키로 사용 |

## 3. 풀이 작성 절차

**3-1. 2단계 README 3절과 같은 절차를 사용합니다.** 모듈 이름만 `stage-03-algorithm-techniques`로 바꾸십시오. 절차는 [2단계 README 3절](../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)에 있습니다.

## 4. 완료 조건

- [ ] 기본 132문제 저장소 채점 통과, BOJ 제출
- [ ] 템플릿 4개 작성: 병합 정렬, lower bound, 에라토스테네스의 체, 투 포인터
- [ ] 강의별 레슨 문서 11개 작성
- [ ] DP 31문제의 테이블 정의와 점화식 기록

## 5. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 0x0E, 0x0F, 부록 A 필수, 부록 B 25문제 | 2027-01-24 | 학습자 |
| 부록 A 권장, 0x10 필수 25문제 | 2027-01-31 | 학습자 |
| 0x10 권장, 부록 C, 0x11 필수 27문제 | 2027-02-07 | 학습자 |
| 0x11 권장, 0x12 28문제 | 2027-02-14 | 학습자 |
| 0x13~0x15 27문제 | 2027-02-21 | 학습자 |
