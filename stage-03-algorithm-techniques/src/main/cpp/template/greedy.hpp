#pragma once
#include <algorithm>
#include <climits>
#include <utility>
#include <vector>

// 모든 구간 [s, e]가 점을 1개 이상 포함하도록 선택하는 최소 점 개수
// 끝점 오름차순 정렬 후 아직 점이 없는 구간의 끝점 선택, O(N log N)
inline int min_stabbing_points(std::vector<std::pair<int, int>> intervals) {
    std::sort(intervals.begin(), intervals.end(),
              [](const auto& a, const auto& b) { return a.second < b.second; });
    int count = 0;
    long long last = LLONG_MIN;
    for (auto [s, e] : intervals) {
        if (s > last) {
            count++;
            last = e;
        }
    }
    return count;
}
