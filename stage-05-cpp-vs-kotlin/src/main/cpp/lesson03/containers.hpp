// 레슨 03: STL 컨테이너와 algorithm 함수 (Kotlin 대응: lesson03/Collections.kt)
#pragma once

#include <algorithm>
#include <functional>
#include <map>
#include <optional>
#include <queue>
#include <set>
#include <string>
#include <utility>
#include <vector>

// map: 키 오름차순 순회 (레드-블랙 트리)
inline std::vector<std::pair<std::string, int>> wordCounts(const std::vector<std::string>& words) {
    std::map<std::string, int> counts;
    for (const auto& w : words) counts[w]++;  // 없는 키는 0으로 삽입 후 증가
    return {counts.begin(), counts.end()};
}

// priority_queue 기본은 최대 힙: top()이 가장 큰 값
inline std::vector<int> largestK(const std::vector<int>& values, int k) {
    std::priority_queue<int> pq(values.begin(), values.end());
    std::vector<int> out;
    while (k-- > 0 && !pq.empty()) {
        out.push_back(pq.top());
        pq.pop();
    }
    return out;
}

// 최소 힙은 비교자 greater<int> 지정
inline std::vector<int> smallestK(const std::vector<int>& values, int k) {
    std::priority_queue<int, std::vector<int>, std::greater<int>> pq(values.begin(), values.end());
    std::vector<int> out;
    while (k-- > 0 && !pq.empty()) {
        out.push_back(pq.top());
        pq.pop();
    }
    return out;
}

// erase-remove: remove는 남길 원소를 앞으로 이동 후 새 끝 반환, erase가 실제 삭제
inline void eraseValue(std::vector<int>& v, int x) { v.erase(std::remove(v.begin(), v.end(), x), v.end()); }

// 정렬 후 중복 제거: unique는 인접 중복만 제거
inline std::vector<int> sortedDistinct(std::vector<int> v) {
    std::sort(v.begin(), v.end());
    v.erase(std::unique(v.begin(), v.end()), v.end());
    return v;
}

// set 이웃 값: x 이상 최소 원소, x 미만 최대 원소
inline std::pair<std::optional<int>, std::optional<int>> neighbors(const std::set<int>& s, int x) {
    std::optional<int> ceil, lower;
    auto it = s.lower_bound(x);
    if (it != s.end()) ceil = *it;
    if (it != s.begin()) lower = *std::prev(it);
    return {lower, ceil};
}
