package lesson03

import java.util.PriorityQueue
import java.util.TreeMap
import java.util.TreeSet

// 레슨 03: Kotlin, Java 컬렉션 (C++ 대응: lesson03/containers.hpp)

// TreeMap: 키 오름차순 순회 (C++ std::map 대응, mutableMapOf는 삽입 순서)
fun wordCounts(words: List<String>): List<Pair<String, Int>> {
    val counts = TreeMap<String, Int>()
    for (w in words) counts[w] = (counts[w] ?: 0) + 1
    return counts.toList()
}

// PriorityQueue 기본은 최소 힙: 최대 힙은 reverseOrder() 지정
fun largestK(values: List<Int>, k: Int): List<Int> {
    val pq = PriorityQueue<Int>(reverseOrder())
    pq.addAll(values)
    return List(minOf(k, pq.size)) { pq.poll() }
}

fun smallestK(values: List<Int>, k: Int): List<Int> {
    val pq = PriorityQueue(values)
    return List(minOf(k, pq.size)) { pq.poll() }
}

// 조건 삭제 1회 호출 (C++ erase-remove 대응)
fun eraseValue(list: MutableList<Int>, x: Int) {
    list.removeAll { it == x }
}

// 중복 제거는 인접 여부와 무관 (C++ sort + unique + erase 대응)
fun sortedDistinct(values: List<Int>): List<Int> = values.distinct().sorted()

// TreeSet 이웃 값: lower(x)는 x 미만 최대, ceiling(x)는 x 이상 최소, 없으면 null
fun neighbors(set: TreeSet<Int>, x: Int): Pair<Int?, Int?> = set.lower(x) to set.ceiling(x)
