#pragma once
#include <cstddef>
#include <vector>

// 정렬된 두 배열 병합: O(N + M)
inline std::vector<int> merge_sorted(const std::vector<int>& a, const std::vector<int>& b) {
    std::vector<int> out(a.size() + b.size());
    std::size_t i = 0, j = 0;
    for (std::size_t k = 0; k < out.size(); k++) {
        // 같은 값이면 a 우선: 안정 정렬 조건
        if (j == b.size() || (i < a.size() && a[i] <= b[j])) out[k] = a[i++];
        else out[k] = b[j++];
    }
    return out;
}

// 구간 [st, en) 정렬, 반환값은 tmp에 기록한 원소 수(복사 횟수 확인용)
inline long long merge_sort(std::vector<int>& arr, std::vector<int>& tmp, int st, int en) {
    if (en - st <= 1) return 0;
    int mid = (st + en) / 2;
    long long copies = merge_sort(arr, tmp, st, mid) + merge_sort(arr, tmp, mid, en);
    int l = st, r = mid;
    for (int k = st; k < en; k++) {
        if (r == en || (l < mid && arr[l] <= arr[r])) tmp[k] = arr[l++];
        else tmp[k] = arr[r++];
    }
    for (int k = st; k < en; k++) arr[k] = tmp[k];
    return copies + (en - st);
}

// 병합 정렬: O(N log N), 안정 정렬, 임시 배열 1개 재사용
inline long long merge_sort(std::vector<int>& arr) {
    std::vector<int> tmp(arr.size());
    return merge_sort(arr, tmp, 0, static_cast<int>(arr.size()));
}
