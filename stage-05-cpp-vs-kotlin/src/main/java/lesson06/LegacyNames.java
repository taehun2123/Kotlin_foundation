package lesson06;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

// 레슨 06: null 표시 어노테이션이 없는 Java 코드, Kotlin에서는 반환 타입이 플랫폼 타입(String!)
public final class LegacyNames {
    private static final Map<Integer, String> NAMES = Map.of(1, "kim", 2, "lee");

    private LegacyNames() {
    }

    // 없는 id는 null 반환
    public static String find(int id) {
        return NAMES.get(id);
    }

    // 원소에 null 포함
    public static List<String> withNull() {
        return Arrays.asList("kim", null);
    }
}
