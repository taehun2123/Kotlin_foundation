// 레슨 02: 값 의미론, 복사와 이동, RAII (Kotlin 대응: lesson02/Memory.kt)
#pragma once

#include <optional>
#include <string>
#include <utility>
#include <vector>

// 복사, 이동, 소멸 횟수 기록 객체
struct Tracker {
    static inline int copies = 0;
    static inline int moves = 0;
    static inline int destroyed = 0;
    std::vector<int> data;

    explicit Tracker(int n) : data(n) {}
    Tracker(const Tracker& other) : data(other.data) { copies++; }
    Tracker(Tracker&& other) noexcept : data(std::move(other.data)) { moves++; }
    ~Tracker() { destroyed++; }

    static void reset() { copies = moves = destroyed = 0; }
};

// 값 전달: 호출마다 복사 1회 (rvalue 인자는 이동 1회)
inline int sizeByValue(Tracker t) { return static_cast<int>(t.data.size()); }

// const 참조 전달: 복사 없음, 수정 불가
inline int sizeByRef(const Tracker& t) { return static_cast<int>(t.data.size()); }

// 값 매개변수 수정: 호출부 vector는 변경 없음
inline void setFirstCopy(std::vector<int> v, int x) { v[0] = x; }

// 참조 매개변수 수정: 호출부 vector 변경
inline void setFirstRef(std::vector<int>& v, int x) { v[0] = x; }

// 포인터 매개변수: nullptr 검사 후 수정
inline bool setFirstPtr(std::vector<int>* v, int x) {
    if (v == nullptr || v->empty()) return false;
    (*v)[0] = x;
    return true;
}

// RAII: 생성자에서 획득, 소멸자에서 해제 (예외로 스코프를 벗어나도 소멸자 실행)
struct Guard {
    std::vector<std::string>& log;
    std::string name;
    Guard(std::vector<std::string>& log, std::string name) : log(log), name(std::move(name)) {
        log.push_back("open " + this->name);
    }
    ~Guard() { log.push_back("close " + name); }
    Guard(const Guard&) = delete;
    Guard& operator=(const Guard&) = delete;
};

// 값이 없을 수 있는 반환: nullptr 대신 optional
inline std::optional<int> findIndex(const std::vector<int>& v, int x) {
    for (int i = 0; i < static_cast<int>(v.size()); i++)
        if (v[i] == x) return i;
    return std::nullopt;
}
