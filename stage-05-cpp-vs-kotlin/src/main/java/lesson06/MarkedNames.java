package lesson06;

import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// 레슨 06: JSpecify 어노테이션을 붙인 Java 코드, Kotlin에서는 String? 또는 String으로 인식
@NullMarked
public final class MarkedNames {
    private static final Map<Integer, String> NAMES = Map.of(1, "kim", 2, "lee");

    private MarkedNames() {
    }

    // @Nullable: Kotlin 타입 String?
    public static @Nullable String find(int id) {
        return NAMES.get(id);
    }

    // @NullMarked 범위의 표시 없는 타입: Kotlin 타입 String
    public static String findOrEmpty(int id) {
        return NAMES.getOrDefault(id, "");
    }
}
