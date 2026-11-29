#include "lesson02/memory.hpp"

#include <cassert>
#include <memory>
#include <stdexcept>

// 값 의미론: 대입과 값 전달은 원소 전체 복사
void valueSemantics() {
    std::vector<int> a{1, 2, 3};
    auto b = a;
    b[0] = 9;
    assert(a[0] == 1 && b[0] == 9);
    setFirstCopy(a, 7);
    assert(a[0] == 1);
    setFirstRef(a, 7);
    assert(a[0] == 7);
    assert(setFirstPtr(&a, 8) && a[0] == 8);
    assert(!setFirstPtr(nullptr, 8));
}

// 복사, 이동 횟수: 값 전달 복사 1, const 참조 0, std::move 이동 1, prvalue 0 (C++17 복사 생략 보장)
void copyAndMove() {
    Tracker t(3);
    Tracker::reset();
    assert(sizeByValue(t) == 3);
    assert(Tracker::copies == 1 && Tracker::destroyed == 1);
    Tracker::reset();
    assert(sizeByRef(t) == 3);
    assert(Tracker::copies == 0 && Tracker::destroyed == 0);
    Tracker::reset();
    assert(sizeByValue(Tracker(5)) == 5);
    assert(Tracker::copies == 0 && Tracker::moves == 0);
    Tracker::reset();
    assert(sizeByValue(std::move(t)) == 3);
    assert(Tracker::copies == 0 && Tracker::moves == 1);
    // vector 이동 생성 후 원본은 빈 vector (표준 보장)
    assert(t.data.empty());
}

// 참조와 포인터: 같은 변수의 별칭, 주소
void referencesAndPointers() {
    int x = 1;
    int& r = x;
    r = 5;
    assert(x == 5);
    int* p = &x;
    *p = 7;
    assert(x == 7 && r == 7);
    p = nullptr;
    assert(p == nullptr);
    static_assert(sizeof(int) == 4 && sizeof(long long) == 8);
    static_assert(sizeof(int*) == 8);
}

// RAII: 스코프 종료 순서의 역순으로 소멸자 실행, 예외 전파 중에도 실행
void raii() {
    std::vector<std::string> log;
    {
        Guard a(log, "a");
        Guard b(log, "b");
    }
    assert((log == std::vector<std::string>{"open a", "open b", "close b", "close a"}));
    log.clear();
    try {
        Guard c(log, "c");
        throw std::runtime_error("fail");
    } catch (const std::runtime_error&) {
        log.push_back("catch");
    }
    assert((log == std::vector<std::string>{"open c", "close c", "catch"}));
}

// 스마트 포인터: unique_ptr 소유권 1개, shared_ptr 참조 수 0이면 해제
void smartPointers() {
    Tracker::reset();
    {
        auto p = std::make_unique<Tracker>(1);
        auto q = std::move(p);
        assert(p == nullptr && q != nullptr);
    }
    assert(Tracker::destroyed == 1);
    Tracker::reset();
    auto s1 = std::make_shared<Tracker>(1);
    {
        auto s2 = s1;
        assert(s1.use_count() == 2);
    }
    assert(s1.use_count() == 1 && Tracker::destroyed == 0);
    s1.reset();
    assert(Tracker::destroyed == 1);
}

// reserve 후 capacity 안의 push_back은 재할당 없음, 원소 주소 유지
void reserveKeepsAddress() {
    std::vector<int> v;
    v.reserve(100);
    v.push_back(1);
    const int* first = &v[0];
    for (int i = 0; i < 99; i++) v.push_back(i);
    assert(&v[0] == first);
}

void optionalValue() {
    assert(findIndex({4, 5, 6}, 5).value() == 1);
    assert(!findIndex({4, 5, 6}, 9).has_value());
    assert(findIndex({4, 5, 6}, 9).value_or(-1) == -1);
}

int main() {
    valueSemantics();
    copyAndMove();
    referencesAndPointers();
    raii();
    smartPointers();
    reserveKeepsAddress();
    optionalValue();
}
