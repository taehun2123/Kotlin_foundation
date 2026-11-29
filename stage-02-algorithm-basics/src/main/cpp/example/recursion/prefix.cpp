#include <bits/stdc++.h>
using namespace std;

// 전위 표기식 계산: 연산자를 읽으면 피연산자 2개를 재귀로 계산
long long eval() {
    string token;
    cin >> token;
    if (token != "+" && token != "-" && token != "*") return stoll(token); // 기저 조건: 정수
    // eval() - eval()은 두 호출의 실행 순서가 미지정이므로 변수에 차례로 저장
    long long a = eval();
    long long b = eval();
    if (token == "+") return a + b;
    if (token == "-") return a - b;
    return a * b;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    cout << eval() << '\n';
}
