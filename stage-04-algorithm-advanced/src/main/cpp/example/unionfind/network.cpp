// 서버 네트워크: 0 연결, 1 같은 네트워크 여부, 2 네트워크 크기
#include <bits/stdc++.h>
using namespace std;

vector<int> parent, sz;

int find(int x) {
    int root = x;
    while (parent[root] != root) root = parent[root];
    while (parent[x] != root) {  // 경로 압축
        int next = parent[x];
        parent[x] = root;
        x = next;
    }
    return root;
}

void unite(int a, int b) {
    a = find(a);
    b = find(b);
    if (a == b) return;
    if (sz[a] < sz[b]) swap(a, b);
    parent[b] = a;
    sz[a] += sz[b];
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, q;
    cin >> n >> q;
    parent.resize(n + 1);
    iota(parent.begin(), parent.end(), 0);
    sz.assign(n + 1, 1);
    while (q--) {
        int op, a;
        cin >> op >> a;
        if (op == 0) {
            int b;
            cin >> b;
            unite(a, b);
        } else if (op == 1) {
            int b;
            cin >> b;
            cout << (find(a) == find(b) ? "YES" : "NO") << '\n';
        } else {
            cout << sz[find(a)] << '\n';
        }
    }
}
