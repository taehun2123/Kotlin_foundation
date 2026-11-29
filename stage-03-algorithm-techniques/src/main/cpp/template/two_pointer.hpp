#pragma once
#include <algorithm>
#include <unordered_map>
#include <vector>

// 합이 limit 이하인 가장 긴 연속 구간 길이, 원소는 0 이상
// r를 1칸씩 확장하고 합이 limit 초과이면 l 이동: 두 포인터 이동 합계 2N 이하
inline int longest_with_sum_at_most(const std::vector<int>& arr, long long limit) {
    int best = 0, l = 0;
    long long sum = 0;
    for (int r = 0; r < static_cast<int>(arr.size()); r++) {
        sum += arr[r];
        // l <= r 검사: limit이 음수이면 빈 구간까지 축소
        while (sum > limit && l <= r) sum -= arr[l++];
        best = std::max(best, r - l + 1);
    }
    return best;
}

// 같은 값이 없는 가장 긴 연속 구간 길이
inline int longest_distinct(const std::vector<int>& arr) {
    std::unordered_map<int, int> cnt;
    int best = 0, l = 0;
    for (int r = 0; r < static_cast<int>(arr.size()); r++) {
        cnt[arr[r]]++;
        while (cnt[arr[r]] > 1) cnt[arr[l++]]--;
        best = std::max(best, r - l + 1);
    }
    return best;
}
