// 배열 기반 트라이
// - 문자: 소문자 a~z
// - 노드 0이 루트, maxNodes = 삽입할 문자열 길이 합 + 1
// - 삭제: 단어 표시와 통과 수만 감소, 노드는 회수하지 않음
#pragma once
#include <array>
#include <string>
#include <vector>

struct Trie {
    std::vector<std::array<int, 26>> nxt;  // -1: 자식 없음
    std::vector<bool> terminal;            // 단어 끝 표시
    std::vector<int> pass;                 // 노드를 지나는 저장 단어 수
    int nodeCount = 1;                     // 루트 포함 사용 노드 수, 다음 새 노드 번호

    explicit Trie(int maxNodes) : nxt(maxNodes), terminal(maxNodes), pass(maxNodes) {
        for (auto& row : nxt) row.fill(-1);
    }

    // 새로 추가하면 true, 이미 있으면 false
    bool insert(const std::string& word) {
        if (contains(word)) return false;
        int cur = 0;
        pass[cur]++;
        for (char ch : word) {
            int c = ch - 'a';
            if (nxt[cur][c] == -1) nxt[cur][c] = nodeCount++;
            cur = nxt[cur][c];
            pass[cur]++;
        }
        terminal[cur] = true;
        return true;
    }

    bool contains(const std::string& word) const {
        int node = walk(word);
        return node != -1 && terminal[node];
    }

    // prefix로 시작하는 저장 단어 수
    int countPrefix(const std::string& prefix) const {
        int node = walk(prefix);
        return node == -1 ? 0 : pass[node];
    }

    // 없는 단어면 false
    bool erase(const std::string& word) {
        if (!contains(word)) return false;
        int cur = 0;
        pass[cur]--;
        for (char ch : word) {
            cur = nxt[cur][ch - 'a'];
            pass[cur]--;
        }
        terminal[cur] = false;
        return true;
    }

    // s의 마지막 노드 번호, 경로가 없으면 -1
    int walk(const std::string& s) const {
        int cur = 0;
        for (char ch : s) {
            cur = nxt[cur][ch - 'a'];
            if (cur == -1) return -1;
        }
        return cur;
    }
};
