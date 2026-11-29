#pragma once
#include <algorithm>
#include <optional>
#include <string>
#include <unordered_map>
#include <unordered_set>
#include <vector>

// 빈도 집계: 평균 O(N)
template <class T>
std::unordered_map<T, int> frequency(const std::vector<T>& items) {
    std::unordered_map<T, int> cnt;
    for (const T& x : items) cnt[x]++;  // 없는 키는 0으로 생성 후 증가
    return cnt;
}

// 처음으로 두 번째 등장한 원소, 없으면 std::nullopt
template <class T>
std::optional<T> first_repeated(const std::vector<T>& items) {
    std::unordered_set<T> seen;
    for (const T& x : items) {
        if (!seen.insert(x).second) return x;
    }
    return std::nullopt;
}

// 철자 구성이 같은 단어 묶음: 문자를 정렬한 문자열을 키로 사용, 첫 등장 순서 유지
inline std::vector<std::vector<std::string>> group_anagrams(const std::vector<std::string>& words) {
    std::unordered_map<std::string, int> group_of;
    std::vector<std::vector<std::string>> groups;
    for (const std::string& w : words) {
        std::string key = w;
        std::sort(key.begin(), key.end());
        auto [it, inserted] = group_of.try_emplace(key, static_cast<int>(groups.size()));
        if (inserted) groups.emplace_back();
        groups[it->second].push_back(w);
    }
    return groups;
}
