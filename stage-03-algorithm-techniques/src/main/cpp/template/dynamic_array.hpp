#pragma once
#include <algorithm>
#include <cstddef>
#include <functional>
#include <memory>
#include <stdexcept>

// 용량이 가득 차면 grow(용량) 크기의 새 배열로 복사, copy_count에 복사한 원소 수 누적
class IntDynamicArray {
public:
    explicit IntDynamicArray(std::size_t initial_capacity = 1,
                             std::function<std::size_t(std::size_t)> grow = [](std::size_t c) { return c * 2; })
        : cap_(std::max<std::size_t>(1, initial_capacity)), data_(new int[cap_]), grow_(std::move(grow)) {}

    void push_back(int x) {
        if (size_ == cap_) {
            std::size_t next = grow_(cap_);
            std::unique_ptr<int[]> bigger(new int[next]);
            std::copy(data_.get(), data_.get() + size_, bigger.get());
            copy_count_ += static_cast<long long>(size_);
            data_ = std::move(bigger);
            cap_ = next;
        }
        data_[size_++] = x;
    }

    int at(std::size_t i) const {
        if (i >= size_) throw std::out_of_range("index out of range");
        return data_[i];
    }

    int pop_back() {
        if (size_ == 0) throw std::out_of_range("empty");
        return data_[--size_];
    }

    std::size_t size() const { return size_; }
    std::size_t capacity() const { return cap_; }
    long long copy_count() const { return copy_count_; }

private:
    std::size_t size_ = 0;
    std::size_t cap_;
    std::unique_ptr<int[]> data_;
    std::function<std::size_t(std::size_t)> grow_;
    long long copy_count_ = 0;
};
