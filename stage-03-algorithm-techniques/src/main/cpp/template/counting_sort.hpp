#pragma once
#include <algorithm>
#include <vector>

// 계수 정렬: 값 범위 [min_value, max_value], O(N + K), K = max_value - min_value + 1
inline std::vector<int> counting_sort(const std::vector<int>& arr, int min_value, int max_value) {
    std::vector<int> cnt(max_value - min_value + 1);
    for (int x : arr) cnt[x - min_value]++;
    std::vector<int> out;
    out.reserve(arr.size());
    for (int v = 0; v < static_cast<int>(cnt.size()); v++) out.insert(out.end(), cnt[v], v + min_value);
    return out;
}

// 기수 정렬(LSD, 10진수): 0 이상 정수, 자릿수 D일 때 O(D(N + 10))
inline std::vector<int> radix_sort(std::vector<int> cur) {
    if (cur.empty()) return cur;
    int mx = *std::max_element(cur.begin(), cur.end());
    for (long long exp = 1; mx / exp > 0; exp *= 10) {
        int cnt[10] = {};
        for (int x : cur) cnt[x / exp % 10]++;
        for (int d = 1; d < 10; d++) cnt[d] += cnt[d - 1];
        std::vector<int> next(cur.size());
        // 뒤에서부터 배치: 같은 자릿값끼리 기존 순서 유지
        for (int i = static_cast<int>(cur.size()) - 1; i >= 0; i--) next[--cnt[cur[i] / exp % 10]] = cur[i];
        cur.swap(next);
    }
    return cur;
}
