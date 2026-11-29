#pragma once
#include <vector>

// 소수 판정: O(sqrt N)
inline bool is_prime(long long n) {
    if (n < 2) return false;
    for (long long i = 2; i * i <= n; i++) {
        if (n % i == 0) return false;
    }
    return true;
}

// 에라토스테네스의 체: is_prime[0..n], O(N log log N)
inline std::vector<bool> sieve(int n) {
    std::vector<bool> prime(n + 1, true);
    prime[0] = false;
    if (n >= 1) prime[1] = false;
    for (long long i = 2; i * i <= n; i++) {
        if (!prime[i]) continue;
        // i * i 미만의 배수는 더 작은 소인수 단계에서 처리 완료
        for (long long j = i * i; j <= n; j += i) prime[j] = false;
    }
    return prime;
}

// 소인수분해: 작은 소인수부터 중복 포함, O(sqrt N)
inline std::vector<long long> prime_factors(long long n) {
    std::vector<long long> out;
    for (long long i = 2; i * i <= n; i++) {
        while (n % i == 0) {
            out.push_back(i);
            n /= i;
        }
    }
    if (n > 1) out.push_back(n);
    return out;
}

// 유클리드 호제법: O(log min(a, b)), 0 이상 정수
inline long long gcd_ll(long long a, long long b) {
    return b == 0 ? a : gcd_ll(b, a % b);
}

// 곱하기 전에 나누기: a * b 오버플로 방지
inline long long lcm_ll(long long a, long long b) {
    return a / gcd_ll(a, b) * b;
}

// 모듈러 거듭제곱: O(log e), 조건 1 <= mod, (mod - 1)^2 <= LLONG_MAX
inline long long mod_pow(long long base, long long e, long long mod) {
    long long result = 1 % mod;
    // C++의 %는 음수 피연산자에서 음수 반환: mod를 더해 0 이상으로 보정
    long long b = (base % mod + mod) % mod;
    for (; e > 0; e >>= 1) {
        if (e & 1) result = result * b % mod;
        b = b * b % mod;
    }
    return result;
}

// 파스칼 삼각형 이항 계수 c[n][k] = c[n-1][k-1] + c[n-1][k]: O(N^2)
inline std::vector<std::vector<int>> binomial_table(int n, int mod) {
    std::vector<std::vector<int>> c(n + 1, std::vector<int>(n + 1));
    for (int i = 0; i <= n; i++) {
        c[i][0] = 1 % mod;
        for (int k = 1; k <= i; k++) c[i][k] = (c[i - 1][k - 1] + c[i - 1][k]) % mod;
    }
    return c;
}
