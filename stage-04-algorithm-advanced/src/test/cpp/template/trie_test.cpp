#include "template/trie.hpp"

#include <cassert>

Trie figureTrie() {
    Trie trie(20);
    for (const char* w : {"ban", "banana", "bat", "cat"}) trie.insert(w);
    return trie;
}

// 그림 11 노드 수, 검색, 통과 수
void figure11() {
    Trie trie = figureTrie();
    assert(trie.nodeCount == 11);
    assert(trie.contains("ban"));
    assert(!trie.contains("bana"));
    assert(!trie.contains("ca"));
    assert(trie.walk("bana") == 4);
    assert(trie.countPrefix("ba") == 3);
    assert(trie.countPrefix("ban") == 2);
    assert(trie.countPrefix("bana") == 1);
    assert(trie.countPrefix("c") == 1);
    assert(trie.countPrefix("") == 4);
    assert(trie.countPrefix("x") == 0);
}

void eraseWord() {
    Trie trie = figureTrie();
    assert(trie.erase("ban"));
    assert(!trie.contains("ban"));
    assert(trie.contains("banana"));
    assert(trie.countPrefix("ban") == 1);
    assert(!trie.erase("ban"));
    assert(!trie.erase("dog"));
    assert(trie.nodeCount == 11);
}

void duplicate() {
    Trie trie(10);
    assert(trie.insert("ab"));
    assert(!trie.insert("ab"));
    assert(trie.countPrefix("a") == 1);
    assert(trie.nodeCount == 3);
}

int main() {
    figure11();
    eraseWord();
    duplicate();
}
