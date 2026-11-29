// 0x08 괄호 짝 검사: (), [], {}
// - 여는 괄호: 스택에 추가
// - 닫는 괄호: 스택 맨 위와 종류 비교
// - 괄호 외 문자: 무시
// - 시간: O(N)
#pragma once
#include <stack>
#include <string>

inline bool isBalanced(const std::string& s) {
    std::stack<char> st;
    for (char ch : s) {
        switch (ch) {
            case '(':
            case '[':
            case '{':
                st.push(ch);
                break;
            case ')':
            case ']':
            case '}': {
                if (st.empty()) return false; // 빈 스택의 top()은 정의되지 않은 동작
                char open = st.top();
                st.pop();
                char expected = ch == ')' ? '(' : ch == ']' ? '[' : '{';
                if (open != expected) return false;
                break;
            }
            default:
                break;
        }
    }
    return st.empty(); // 남은 여는 괄호가 있으면 실패
}
