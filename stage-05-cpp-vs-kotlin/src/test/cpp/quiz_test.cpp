// 레슨 01~06 퀴즈 정답과 흔한 실수 표의 C++ 동작 검증 (Kotlin 동작은 QuizAnswersTest.kt)
// - 컴파일 오류, 경고 퀴즈: 임시 파일로 확인, 이 파일에 미포함
// - 정의되지 않은 동작: assert 대상 아님, 레슨 문서에만 설명
#include <algorithm>
#include <cassert>
#include <map>
#include <numeric>
#include <queue>
#include <sstream>
#include <string>
#include <vector>

#include "lesson02/memory.hpp"
#include "lesson06/classes.hpp"

// 흔한 실수: break 누락 switch
int daysWithoutBreak(int month) {
    int days = 0;
    switch (month) {
        case 2:
            days = 28;
        case 4:
        case 6:
        case 9:
        case 11:
            days = 30;
        default:
            days = 31;
    }
    return days;
}

void lesson01() {
    // Q1 substr(위치, 길이)
    std::string s = "kotlin";
    assert(s.substr(1, 3) == "otl");
    // Q2 stoi는 앞쪽 숫자만 해석
    assert(std::stoi("12a") == 12);
    // Q3 값 캡처
    int base = 1;
    auto f = [base] { return base; };
    base = 100;
    assert(f() == 1);
    // 흔한 실수: break 누락, find 결과 0, char 산술 출력
    assert(daysWithoutBreak(4) == 31 && daysWithoutBreak(2) == 31);
    assert(s.find('k') == 0);
    std::ostringstream out;
    out << 'a' + 1;
    assert(out.str() == "98");
    out.str("");
    out << static_cast<char>('a' + 1);
    assert(out.str() == "b");
}

void lesson02() {
    // Q1 vector 대입은 복사
    std::vector<int> a{1, 2, 3};
    auto b = a;
    b[0] = 9;
    assert(a[0] == 1);
    // Q2 복사 횟수 1, 0, 0
    Tracker t(3);
    Tracker::reset();
    sizeByValue(t);
    int byValue = Tracker::copies;
    Tracker::reset();
    sizeByRef(t);
    int byRef = Tracker::copies;
    Tracker::reset();
    sizeByValue(Tracker(5));
    int temporary = Tracker::copies + Tracker::moves;
    assert(byValue == 1 && byRef == 0 && temporary == 0);
    // 흔한 실수: 이동 생성 후 vector 원본은 빈 상태
    std::vector<int> moved{1, 2};
    std::vector<int> target(std::move(moved));
    assert(moved.empty() && target.size() == 2);
}

void lesson03() {
    // Q1 priority_queue 기본 최대 힙
    std::priority_queue<int> pq;
    for (int x : {3, 1, 2}) pq.push(x);
    assert(pq.top() == 3);
    // Q2 operator[]는 없는 키 삽입
    std::map<std::string, int> m;
    if (m["a"] == 0) {
    }
    assert(m.size() == 1);
    // Q3 unique는 인접 중복만 제거
    std::vector<int> v{1, 1, 2, 1};
    v.erase(std::unique(v.begin(), v.end()), v.end());
    assert((v == std::vector<int>{1, 2, 1}));
    // 흔한 실수: remove 후 erase 누락, accumulate 초기값 타입
    std::vector<int> w{1, 2, 1, 3};
    std::remove(w.begin(), w.end(), 1);
    assert(w.size() == 4);
    std::vector<double> halves{0.5, 0.5};
    assert(std::accumulate(halves.begin(), halves.end(), 0) == 0);
    std::vector<long long> big{2'000'000'000LL, 2'000'000'000LL};
    assert(std::accumulate(big.begin(), big.end(), 0LL) == 4'000'000'000LL);
}

void lesson06() {
    // 기반 클래스 참조로 비가상 함수 호출
    Derived d;
    const Base& b = d;
    assert(b.name() == "base" && b.vname() == "derived");
}

int main() {
    lesson01();
    lesson02();
    lesson03();
    lesson06();
}
