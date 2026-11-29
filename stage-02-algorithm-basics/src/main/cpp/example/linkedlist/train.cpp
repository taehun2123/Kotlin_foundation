#include <bits/stdc++.h>
using namespace std;

// 열차 편성: 칸 번호를 주소로 사용하는 배열 연결 리스트, 0번은 더미 노드
const int MX = 200'001;
int pre[MX], nxt[MX];

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    fill(pre, pre + MX, -1);
    fill(nxt, nxt + MX, -1);
    int n, q;
    cin >> n >> q;
    for (int i = 1; i <= n; i++) {
        pre[i] = i - 1;
        nxt[i - 1] = i;
    }
    while (q--) {
        char op;
        int x;
        cin >> op >> x;
        if (op == 'A') { // x 뒤에 y 연결
            int y;
            cin >> y;
            pre[y] = x;
            nxt[y] = nxt[x];
            if (nxt[x] != -1) pre[nxt[x]] = y;
            nxt[x] = y;
        } else { // x 분리
            nxt[pre[x]] = nxt[x];
            if (nxt[x] != -1) pre[nxt[x]] = pre[x];
        }
    }
    if (nxt[0] == -1) {
        cout << "EMPTY\n";
        return 0;
    }
    for (int cur = nxt[0]; cur != -1; cur = nxt[cur]) cout << cur << (nxt[cur] == -1 ? '\n' : ' ');
}
