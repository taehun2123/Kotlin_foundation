package lesson06

import java.nio.file.Path
import java.time.LocalDate
import java.util.TreeMap

// 레슨 06: Kotlin에서 Java 호출, 대상 코드는 JDK 클래스, Member.java, JavaTools.java

// JDK 클래스 직접 사용: getDayOfWeek()를 프로퍼티 dayOfWeek로 호출
fun weekdayOf(year: Int, month: Int, day: Int): String = LocalDate.of(year, month, day).dayOfWeek.name

// java.util.TreeMap: Kotlin 인덱스 연산자 []로 get, put 호출
fun firstKeyAtLeast(keys: List<Int>, x: Int): Int? {
    val map = TreeMap<Int, String>()
    for (k in keys) map[k] = "v$k"
    return map.ceilingKey(x)
}

// getName, setName, isActive, setActive를 프로퍼티 문법으로 호출
fun memberSummary(): String {
    val member = Member()
    member.name = "kim"
    member.isActive = true
    return "${member.name} ${member.isActive}"
}

// SAM 변환: Validator 구현 객체 대신 람다 전달
fun countLong(items: List<String>): Int = JavaTools.countValid(items) { it.length >= 3 }

// readFirstLine은 throws IOException이지만 Kotlin은 try 없이 컴파일
fun firstLine(path: Path): String = JavaTools.readFirstLine(path)
