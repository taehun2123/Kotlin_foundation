#include <bits/stdc++.h>
using namespace std;

// 성적 정렬: 점수 내림차순, 점수가 같으면 이름 사전 순
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<pair<int, string>> v(n);
    for (auto& [score, name] : v) cin >> name >> score; // 참조로 받아야 벡터 원소에 저장
    sort(v.begin(), v.end(), [](const pair<int, string>& a, const pair<int, string>& b) {
        if (a.first != b.first) return a.first > b.first;
        return a.second < b.second;
    });
    for (const auto& [score, name] : v) cout << name << ' ' << score << '\n';
}
