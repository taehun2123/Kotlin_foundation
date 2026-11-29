package lesson06

// 레슨 06: build.gradle.kts의 allOpen, noArg 설정 대상 어노테이션
// plugin.spring은 @Component 계열, plugin.jpa는 @Entity 계열을 같은 방식으로 지정

// allOpen 대상: plugin.spring의 @Service 위치
annotation class ProxyTarget

// noArg 대상: plugin.jpa의 @Entity 위치
annotation class EntityLike

// 어노테이션 없음: final 클래스, final 메서드 (C++ 비가상 멤버 함수와 같은 기본값)
class PlainService {
    fun work(): String = "plain"
}

// allOpen 적용: open 키워드 없이 open 클래스, open 메서드로 컴파일
@ProxyTarget
class OpenedService {
    fun work(): String = "opened"
}

// 메타 어노테이션: @Service가 @Component를 포함하는 구조와 같음
@ProxyTarget
annotation class ServiceLike

// @ServiceLike만 붙여도 allOpen 적용
@ServiceLike
class MetaOpenedService {
    fun work(): String = "meta"
}

// 어노테이션 없음: 주 생성자만 존재 (C++ 사용자 정의 생성자만 있는 struct와 같은 상태)
class PlainSolve(val problemId: Int, val minutes: Int)

// noArg 적용: 인자 없는 생성자 추가, 리플렉션으로만 호출 가능
// 인자 없는 생성자는 프로퍼티 초기값(memo = "없음")을 실행하지 않음
@EntityLike
class Solve(val problemId: Int, val minutes: Int) {
    val memo: String = "없음"
}

// data class: 인자 없는 생성자 없음, 컴파일 결과에 매개변수 이름 정보 없음
data class SolveDto(val problemId: Int, val minutes: Int)
