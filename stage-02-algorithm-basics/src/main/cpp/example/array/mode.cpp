#include <bits/stdc++.h>
using namespace std;

// 최빈값: 값 범위 -1000~1000을 인덱스 0~2000으로 이동한 빈도 배열
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    int cnt[2001] = {}; // 지역 배열은 = {} 없이 선언하면 쓰레기 값
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        cnt[x + 1000]++;
    }
    int best = 0;
    for (int i = 1; i <= 2000; i++)
        if (cnt[i] > cnt[best]) best = i; // 같은 개수면 작은 값 유지
    cout << best - 1000 << ' ' << cnt[best] << '\n';
}
