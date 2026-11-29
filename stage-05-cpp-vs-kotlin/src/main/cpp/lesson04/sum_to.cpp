// 1부터 n까지의 합: 컴파일 결과 비교용 (Kotlin 대응: lesson04/SumTo.kt)
long long sumTo(int n) {
    long long sum = 0;
    for (int i = 1; i <= n; i++) sum += i;
    return sum;
}
