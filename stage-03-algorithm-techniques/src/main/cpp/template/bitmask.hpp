#pragma once
#include <cassert>
#include <vector>

// 마스크의 i번 비트가 1이면 i번 원소 선택
inline std::vector<int> members_of(int mask, int n) {
    std::vector<int> out;
    for (int i = 0; i < n; i++) {
        if (mask & (1 << i)) out.push_back(i);
    }
    return out;
}

// 부분집합 2^n개의 합 sums[mask]: O(2^n × n)
inline std::vector<long long> subset_sums(const std::vector<int>& arr) {
    int n = static_cast<int>(arr.size());
    assert(n <= 30);  // 1 << 31은 int 범위 초과
    std::vector<long long> sums(1 << n);
    for (int mask = 0; mask < (1 << n); mask++) {
        for (int i = 0; i < n; i++) {
            if (mask & (1 << i)) sums[mask] += arr[i];
        }
    }
    return sums;
}

// mask의 부분 마스크 전체를 큰 값부터 순회: sub = (sub - 1) & mask
inline std::vector<int> submasks(int mask) {
    std::vector<int> out;
    for (int sub = mask;; sub = (sub - 1) & mask) {
        out.push_back(sub);
        if (sub == 0) break;
    }
    return out;
}
