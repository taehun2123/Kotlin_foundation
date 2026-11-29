#include <bits/stdc++.h>
using namespace std;

// 최대 지연 최소화: 마감 시각 오름차순 처리, O(N log N)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<pair<long long, long long>> tasks(n);  // (마감 시각, 소요 시간)
    for (auto& [deadline, duration] : tasks) cin >> duration >> deadline;
    sort(tasks.begin(), tasks.end());
    long long time = 0, worst = 0;
    for (auto& [deadline, duration] : tasks) {
        time += duration;
        worst = max(worst, time - deadline);
    }
    cout << worst << '\n';
}
