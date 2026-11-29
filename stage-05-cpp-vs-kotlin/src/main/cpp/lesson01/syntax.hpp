// 레슨 01: Kotlin 문법과 대응하는 C++ 코드 (Kotlin 대응: lesson01/Syntax.kt)
#pragma once

#include <algorithm>
#include <stdexcept>
#include <string>
#include <vector>

// 함수: 반환 타입을 이름 앞에 선언
inline int add(int a, int b) { return a + b; }

// 기본값 매개변수: 뒤쪽 매개변수부터 지정, 이름 지정 호출 없음
inline std::string repeatText(const std::string& text, int times = 2) {
    std::string out;
    for (int i = 0; i < times; i++) out += text;
    return out;
}

// if는 문장: 값이 필요하면 return 또는 삼항 연산자
inline std::string grade(int score) {
    if (score >= 90) return "A";
    if (score >= 80) return "B";
    return "C";
}

// switch: case마다 return 또는 break, 누락 시 다음 case 실행
inline int daysIn(int month) {
    switch (month) {
        case 2:
            return 28;
        case 4:
        case 6:
        case 9:
        case 11:
            return 30;
        default:
            return 31;
    }
}

// 클래스: struct 멤버 기본 public, == 연산자는 직접 정의 (C++17)
struct Point {
    int x;
    int y;
    Point(int x, int y) : x(x), y(y) {}
    int dist2() const { return x * x + y * y; }
    bool operator==(const Point& other) const { return x == other.x && y == other.y; }
};

// 템플릿: 호출한 타입마다 컴파일 시점에 별도 함수 생성, T에 < 연산자 필요
template <class T>
T largest(const std::vector<T>& values) {
    if (values.empty()) throw std::invalid_argument("empty");
    T best = values[0];
    for (const T& x : values)
        if (best < x) best = x;
    return best;
}

// 람다: 캡처 목록 [limit]로 바깥 변수를 값으로 복사
inline int countAbove(const std::vector<int>& values, int limit) {
    return static_cast<int>(std::count_if(values.begin(), values.end(), [limit](int x) { return x > limit; }));
}

// 예외: 숫자 아님은 stoi가 std::invalid_argument, 0 이하는 직접 throw
inline int parsePositive(const std::string& text) {
    int value = std::stoi(text);
    if (value <= 0) throw std::out_of_range("not positive: " + text);
    return value;
}

// 문자열: find 실패 시 npos, substr(시작 위치, 길이)
inline std::string between(const std::string& s, char open, char close) {
    auto l = s.find(open);
    if (l == std::string::npos) return "";
    auto r = s.find(close, l + 1);
    if (r == std::string::npos) return "";
    return s.substr(l + 1, r - l - 1);
}
