package lesson06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// 레슨 06: Kotlin에서 호출할 Java API, 호출 코드는 JavaFromKotlin.kt
public final class JavaTools {
    private JavaTools() {
    }

    // 추상 메서드 1개인 Java 인터페이스: Kotlin 람다로 전달 가능 (SAM 변환)
    @FunctionalInterface
    public interface Validator {
        boolean validate(String text);
    }

    public static int countValid(List<String> items, Validator validator) {
        int count = 0;
        for (String item : items) {
            if (validator.validate(item)) count++;
        }
        return count;
    }

    // checked exception 선언: Java 호출부는 try 또는 throws 필수, Kotlin 호출부는 선택
    public static String readFirstLine(Path path) throws IOException {
        return Files.readAllLines(path).get(0);
    }
}
