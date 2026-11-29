// 정렬 컨테이너 이웃 값 조회
// - 대상: std::set, std::multiset, std::map, std::multimap
// - 반환: 조건을 만족하는 키, 없으면 std::nullopt
#pragma once
#include <iterator>
#include <map>
#include <optional>
#include <set>
#include <utility>

// set 원소는 값 자체, map 원소는 pair의 first가 키
template <class T>
inline const T& keyOf(const T& v) { return v; }

template <class K, class V>
inline const K& keyOf(const std::pair<const K, V>& p) { return p.first; }

// x 이상 최소 키
template <class C, class K>
inline std::optional<typename C::key_type> ceilingKey(const C& c, const K& x) {
    auto it = c.lower_bound(x);
    if (it == c.end()) return std::nullopt;
    return keyOf(*it);
}

// x 초과 최소 키
template <class C, class K>
inline std::optional<typename C::key_type> higherKey(const C& c, const K& x) {
    auto it = c.upper_bound(x);
    if (it == c.end()) return std::nullopt;
    return keyOf(*it);
}

// x 이하 최대 키, begin()의 prev는 정의되지 않은 동작이므로 먼저 검사
template <class C, class K>
inline std::optional<typename C::key_type> floorKey(const C& c, const K& x) {
    auto it = c.upper_bound(x);
    if (it == c.begin()) return std::nullopt;
    return keyOf(*std::prev(it));
}

// x 미만 최대 키
template <class C, class K>
inline std::optional<typename C::key_type> lowerKey(const C& c, const K& x) {
    auto it = c.lower_bound(x);
    if (it == c.begin()) return std::nullopt;
    return keyOf(*std::prev(it));
}

// multiset에서 x 1개 제거, x가 없으면 false. erase(x)는 같은 값 전체 제거
inline bool eraseOne(std::multiset<int>& ms, int x) {
    auto it = ms.find(x);
    if (it == ms.end()) return false;
    ms.erase(it);
    return true;
}

// x와 차이가 가장 작은 값, 차이가 같으면 작은 값, 비어 있으면 nullopt
inline std::optional<int> closestKey(const std::multiset<int>& ms, int x) {
    auto lo = floorKey(ms, x);
    auto hi = ceilingKey(ms, x);
    if (!lo) return hi;
    if (!hi) return lo;
    // 차이는 long long: 값이 ±2×10^9이면 int 뺄셈 범위 초과
    return 1LL * x - *lo <= 1LL * *hi - x ? lo : hi;
}
