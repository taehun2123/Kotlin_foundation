#include "lesson01/syntax.hpp"

#include <cassert>
#include <climits>
#include <type_traits>

// 함수, 기본값, 제어문
void functions() {
    assert(add(2, 3) == 5);
    assert(repeatText("ab") == "abab");
    assert(repeatText("ab", 3) == "ababab");
    assert(grade(95) == "A" && grade(85) == "B" && grade(10) == "C");
    assert(daysIn(2) == 28 && daysIn(9) == 30 && daysIn(12) == 31);
}

// 클래스: 직접 정의한 operator==
void classes() {
    Point p{3, 4};
    assert(p.dist2() == 25);
    assert(p == Point(3, 4));
    assert(!(p == Point(4, 3)));
}

// 템플릿: 타입마다 별도 함수, 반환 타입은 인자 타입
void templates() {
    assert(largest(std::vector<int>{3, 9, 2}) == 9);
    assert(largest(std::vector<std::string>{"kotlin", "cpp"}) == "kotlin");
    static_assert(std::is_same_v<decltype(largest(std::vector<double>{})), double>);
    bool thrown = false;
    try {
        largest(std::vector<int>{});
    } catch (const std::invalid_argument&) {
        thrown = true;
    }
    assert(thrown);
}

// 람다: 값 캡처는 생성 시점 복사, 참조 캡처는 원본 참조
void lambdas() {
    assert(countAbove({1, 5, 7, 10}, 5) == 2);
    int base = 1;
    auto byValue = [base] { return base; };
    auto byRef = [&base] { return base; };
    base = 100;
    assert(byValue() == 1);
    assert(byRef() == 100);
}

// 예외: stoi는 앞쪽 숫자만 해석, 숫자로 시작하지 않으면 invalid_argument
void exceptions() {
    assert(parsePositive("42") == 42);
    assert(parsePositive("12a") == 12);
    bool invalid = false, range = false;
    try {
        parsePositive("abc");
    } catch (const std::invalid_argument&) {
        invalid = true;
    }
    try {
        parsePositive("-3");
    } catch (const std::out_of_range& e) {
        range = std::string(e.what()) == "not positive: -3";
    }
    assert(invalid && range);
}

// 문자열: substr(위치, 길이), find 실패 npos
void strings() {
    assert(between("f(ab)c", '(', ')') == "ab");
    assert(between("no paren", '(', ')').empty());
    std::string s = "kotlin";
    assert(s.substr(1, 3) == "otl");
    assert(s.find('z') == std::string::npos);
    assert(std::to_string(12) + "3" == "123");
}

// 기본 타입: 0 방향 버림 나눗셈, char 산술 결과 int, unsigned 순환
void types() {
    assert(-7 / 2 == -3);
    assert(-7 % 2 == -1);
    static_assert(std::is_same_v<decltype('a' + 1), int>);
    assert('a' + 1 == 98);
    assert(static_cast<char>('a' + 1) == 'b');
    unsigned int u = UINT_MAX;
    u += 1;
    assert(u == 0);
    long long big = 2'000'000'000LL + 2'000'000'000LL;
    assert(big == 4'000'000'000LL);
}

int main() {
    functions();
    classes();
    templates();
    lambdas();
    exceptions();
    strings();
    types();
}
