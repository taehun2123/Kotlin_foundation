// 단어장: add 단어 길이 합 ≤ 200,000이므로 노드 최대 200,001개
#include <bits/stdc++.h>
using namespace std;

const int MX = 200'000 + 1;
int nxt[MX][26];
bool terminal[MX];
int pass[MX];  // 노드를 지나는 저장 단어 수
int nodeCount = 1;

int walk(const string& s) {
    int cur = 0;
    for (char ch : s) {
        cur = nxt[cur][ch - 'a'];
        if (cur == -1) return -1;
    }
    return cur;
}

bool contains(const string& w) {
    int node = walk(w);
    return node != -1 && terminal[node];
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    memset(nxt, -1, sizeof nxt);  // -1은 모든 바이트가 0xFF이므로 memset 가능
    int q;
    cin >> q;
    while (q--) {
        string op, w;
        cin >> op >> w;
        if (op == "add") {
            if (contains(w)) continue;
            int cur = 0;
            pass[cur]++;
            for (char ch : w) {
                int c = ch - 'a';
                if (nxt[cur][c] == -1) nxt[cur][c] = nodeCount++;
                cur = nxt[cur][c];
                pass[cur]++;
            }
            terminal[cur] = true;
        } else if (op == "del") {
            if (!contains(w)) continue;
            int cur = 0;
            pass[cur]--;
            for (char ch : w) {
                cur = nxt[cur][ch - 'a'];
                pass[cur]--;
            }
            terminal[cur] = false;
        } else if (op == "has") {
            cout << (contains(w) ? "YES" : "NO") << '\n';
        } else {
            int node = walk(w);
            cout << (node == -1 ? 0 : pass[node]) << '\n';
        }
    }
}
