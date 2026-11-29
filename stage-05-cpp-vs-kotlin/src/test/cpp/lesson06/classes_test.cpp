#include "lesson06/classes.hpp"

#include <cassert>
#include <type_traits>

// 기반 클래스 참조 호출: 비가상 함수는 선언 타입, 가상 함수는 실제 객체 타입 기준
void dispatch() {
    Derived d;
    const Base& b = d;
    assert(d.name() == "derived");
    assert(b.name() == "base");
    assert(b.vname() == "derived");
}

// final, 기본 생성자 여부는 타입 특성으로 컴파일 시점 확인
void traits() {
    static_assert(std::is_final_v<Sealed>);
    static_assert(!std::is_final_v<Base>);
    static_assert(!std::is_default_constructible_v<WithCtor>);
    static_assert(std::is_default_constructible_v<Plain>);
    assert(Plain{}.id == 0);
}

int main() {
    dispatch();
    traits();
}
