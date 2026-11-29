// KMP 문자열 검색
// - failure: 실패 함수, O(M)
// - kmpSearch: 0 기준 시작 위치 목록, 겹치는 위치 포함, O(N + M)
#pragma once
#include <string>
#include <vector>

// f[i]: p[0..i]에서 접두사와 접미사가 같은 최대 길이(자기 자신 제외)
inline std::vector<int> failure(const std::string& p) {
    std::vector<int> f(p.size());
    int j = 0;
    for (int i = 1; i < (int)p.size(); i++) {
        while (j > 0 && p[i] != p[j]) j = f[j - 1];
        if (p[i] == p[j]) j++;
        f[i] = j;
    }
    return f;
}

// pattern은 1글자 이상
inline std::vector<int> kmpSearch(const std::string& text, const std::string& pattern) {
    std::vector<int> f = failure(pattern), result;
    const int m = pattern.size();
    int j = 0;
    for (int i = 0; i < (int)text.size(); i++) {
        while (j > 0 && text[i] != pattern[j]) j = f[j - 1];
        if (text[i] == pattern[j]) j++;
        if (j == m) {
            result.push_back(i - m + 1);
            j = f[j - 1];  // 겹치는 다음 위치 검색
        }
    }
    return result;
}
