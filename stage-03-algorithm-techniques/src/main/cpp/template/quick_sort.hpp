#pragma once
#include <utility>
#include <vector>

// 구간 [lo, hi] 정렬, 피벗은 가운데 원소
inline void quick_sort(std::vector<int>& arr, int lo, int hi) {
    if (lo >= hi) return;
    int pivot = arr[lo + (hi - lo) / 2];
    int l = lo, r = hi;
    while (l <= r) {
        // 피벗과 같은 값에서 정지: 같은 값이 많아도 구간을 양쪽으로 분할
        while (arr[l] < pivot) l++;
        while (arr[r] > pivot) r--;
        if (l <= r) std::swap(arr[l++], arr[r--]);
    }
    quick_sort(arr, lo, r);
    quick_sort(arr, l, hi);
}

// 퀵 정렬: 평균 O(N log N), 최악 O(N^2), 추가 배열 없음, 불안정 정렬
inline void quick_sort(std::vector<int>& arr) {
    quick_sort(arr, 0, static_cast<int>(arr.size()) - 1);
}
