// 0x04 배열 기반 이중 연결 리스트
// - 주소 0: 더미 노드, 값 없음
// - dat: 값, pre: 이전 노드 주소, nxt: 다음 노드 주소, -1: 노드 없음
// - insert, erase: O(1), values: O(N)
#pragma once
#include <vector>

struct ArrayLinkedList {
    std::vector<int> dat, pre, nxt;
    int unused = 1; // 다음 insert가 사용할 주소, 삭제한 주소는 재사용하지 않음

    // capacity: 전체 insert 횟수 상한
    explicit ArrayLinkedList(int capacity)
        : dat(capacity + 1, -1), pre(capacity + 1, -1), nxt(capacity + 1, -1) {}

    // addr 노드 뒤에 num 삽입 후 새 노드 주소 반환
    int insert(int addr, int num) {
        int cur = unused++;
        dat[cur] = num;
        pre[cur] = addr;
        nxt[cur] = nxt[addr];
        if (nxt[addr] != -1) pre[nxt[addr]] = cur; // 마지막 노드 뒤 삽입이면 생략
        nxt[addr] = cur;
        return cur;
    }

    // addr 노드 삭제, 더미 노드(0) 삭제 금지
    void erase(int addr) {
        nxt[pre[addr]] = nxt[addr];
        if (nxt[addr] != -1) pre[nxt[addr]] = pre[addr];
    }

    // 더미 다음 노드부터 끝까지의 값 목록
    std::vector<int> values() const {
        std::vector<int> out;
        for (int cur = nxt[0]; cur != -1; cur = nxt[cur]) out.push_back(dat[cur]);
        return out;
    }
};
