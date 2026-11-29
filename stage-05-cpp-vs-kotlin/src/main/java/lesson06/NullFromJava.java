package lesson06;

// 레슨 06: Java에서 Kotlin 함수에 null 전달, javac는 Kotlin의 null 정보를 검사하지 않으므로 컴파일 성공
public final class NullFromJava {
    private NullFromJava() {
    }

    public static String greetNull() {
        return NullBoundaryKt.greet(null);
    }
}
