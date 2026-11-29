// 0x0C 백트래킹
// - permutations: 1~n에서 서로 다른 m개 나열, 사전 순, 결과 n! / (n - m)!개
// - combinations: 1~n에서 m개 오름차순 선택, 사전 순, 결과 C(n, m)개
#pragma once
#include <vector>

namespace backtracking_detail {
inline void pickPerm(int k, int n, int m, std::vector<int>& arr, std::vector<bool>& isUsed,
                     std::vector<std::vector<int>>& result) {
    if (k == m) {
        result.push_back(arr); // push_back은 arr의 복사본 저장
        return;
    }
    for (int i = 1; i <= n; i++) {
        if (isUsed[i]) continue;
        arr[k] = i;
        isUsed[i] = true;
        pickPerm(k + 1, n, m, arr, isUsed, result);
        isUsed[i] = false; // 선택 취소
    }
}

inline void pickComb(int k, int start, int n, int m, std::vector<int>& arr, std::vector<std::vector<int>>& result) {
    if (k == m) {
        result.push_back(arr);
        return;
    }
    for (int i = start; i <= n; i++) {
        arr[k] = i;
        pickComb(k + 1, i + 1, n, m, arr, result); // 다음 원소는 i보다 큰 수에서 선택
    }
}
}  // namespace backtracking_detail

inline std::vector<std::vector<int>> permutations(int n, int m) {
    std::vector<std::vector<int>> result;
    std::vector<int> arr(m);
    std::vector<bool> isUsed(n + 1);
    backtracking_detail::pickPerm(0, n, m, arr, isUsed, result);
    return result;
}

inline std::vector<std::vector<int>> combinations(int n, int m) {
    std::vector<std::vector<int>> result;
    std::vector<int> arr(m);
    backtracking_detail::pickComb(0, 1, n, m, arr, result);
    return result;
}
