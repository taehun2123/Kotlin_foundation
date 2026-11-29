#pragma once
#include <array>
#include <cassert>
#include <cstddef>
#include <string>
#include <vector>

inline bool is_palindrome(const std::string& s) {
    if (s.empty()) return true;
    std::size_t l = 0, r = s.size() - 1;
    while (l < r) {
        if (s[l++] != s[r--]) return false;
    }
    return true;
}

// 소문자 빈도: cnt[0]은 'a'의 개수
inline std::array<int, 26> letter_count(const std::string& s) {
    std::array<int, 26> cnt{};
    for (char c : s) {
        if ('a' <= c && c <= 'z') cnt[c - 'a']++;
    }
    return cnt;
}

// 연속 같은 문자 압축: "aaabcc" → "a3b1c2"
inline std::string run_length(const std::string& s) {
    std::string out;
    for (std::size_t i = 0, j = 0; i < s.size(); i = j) {
        while (j < s.size() && s[j] == s[i]) j++;
        out += s[i];
        out += std::to_string(j - i);
    }
    return out;
}

// 겹침을 허용한 패턴 등장 횟수: "aaa"에서 "aa"는 2회
inline int count_occurrences(const std::string& text, const std::string& pattern) {
    assert(!pattern.empty());
    int count = 0;
    for (std::size_t pos = text.find(pattern); pos != std::string::npos; pos = text.find(pattern, pos + 1)) count++;
    return count;
}

// 구분 문자 기준 분리: 연속 구분 문자 사이의 빈 문자열 포함, "a,,b" → ["a", "", "b"]
inline std::vector<std::string> split(const std::string& s, char delim) {
    std::vector<std::string> out(1);
    for (char c : s) {
        if (c == delim) out.emplace_back();
        else out.back() += c;
    }
    return out;
}
