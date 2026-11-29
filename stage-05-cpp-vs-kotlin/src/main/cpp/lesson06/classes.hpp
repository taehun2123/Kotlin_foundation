// 레슨 06: C++ 상속 기본값, 기본 생성자 (Kotlin 대응: lesson06/Proxies.kt)
#pragma once

#include <string>

// 비가상 함수 name(), 가상 함수 vname(): 기반 클래스 참조로 호출 시 결과가 다름
struct Base {
    std::string name() const { return "base"; }
    virtual std::string vname() const { return "base"; }
    virtual ~Base() = default;
};

struct Derived : Base {
    std::string name() const { return "derived"; }  // 재정의 아님, 이름 가림
    std::string vname() const override { return "derived"; }
};

// final 클래스: 상속 불가 (Kotlin 클래스 기본값)
struct Sealed final {
    int value = 0;
};

// 사용자 정의 생성자만 있는 struct: 기본 생성자 없음 (Kotlin 주 생성자 클래스 대응)
struct WithCtor {
    int id;
    explicit WithCtor(int id) : id(id) {}
};

// 멤버 기본값만 있는 struct: 기본 생성자 자동 생성
struct Plain {
    int id = 0;
};
