// 0x03 배열 연산
// - insertAt, eraseAt: arr[0, len) 구간 사용, 뒤 원소 이동으로 O(N)
// - letterCounts, valueCounts: 값을 인덱스로 사용하는 빈도 배열, O(N)
#pragma once
#include <string>
#include <vector>

// idx 위치에 num 삽입 후 새 길이 반환, arr 크기는 len + 1 이상
inline int insertAt(int arr[], int len, int idx, int num) {
    for (int i = len; i > idx; i--) arr[i] = arr[i - 1]; // 맨 뒤부터 이동해야 값 보존
    arr[idx] = num;
    return len + 1;
}

// idx 위치 원소 삭제 후 새 길이 반환
inline int eraseAt(int arr[], int len, int idx) {
    for (int i = idx; i < len - 1; i++) arr[i] = arr[i + 1];
    return len - 1;
}

// 소문자 문자열의 알파벳별 개수
inline std::vector<int> letterCounts(const std::string& s) {
    std::vector<int> cnt(26);
    for (char ch : s) cnt[ch - 'a']++;
    return cnt;
}

// -offset 이상 offset 이하 정수의 빈도, 인덱스 = 값 + offset
inline std::vector<int> valueCounts(const std::vector<int>& values, int offset) {
    std::vector<int> cnt(2 * offset + 1);
    for (int x : values) cnt[x + offset]++;
    return cnt;
}
