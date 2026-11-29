#include <bits/stdc++.h>
using namespace std;

// 간격 순열: 이웃한 두 수의 차가 2 이상인 1~N 순열, 사전 순
int n, cnt;
int arr[8];
bool isUsed[9];
string out;

void pick(int k) {
    if (k == n) {
        cnt++;
        for (int i = 0; i < n; i++) {
            out += to_string(arr[i]);
            out += i + 1 == n ? '\n' : ' ';
        }
        return;
    }
    for (int i = 1; i <= n; i++) {
        if (isUsed[i]) continue;
        if (k > 0 && abs(arr[k - 1] - i) < 2) continue; // 조건 위반 시 다음 단계 생략
        arr[k] = i;
        isUsed[i] = true;
        pick(k + 1);
        isUsed[i] = false;
    }
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    cin >> n;
    pick(0);
    cout << cnt << '\n' << out;
}
