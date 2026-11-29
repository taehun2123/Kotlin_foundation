# 레슨 06. JVM과 Spring 준비

> **요약** (기준일 2026-11-29)
>
> - Kotlin은 JDK 클래스와 Java 라이브러리를 변환 코드 없이 호출하고, Java getter는 프로퍼티, 함수형 인터페이스 인자는 람다로 사용
> - Kotlin 클래스와 메서드는 기본 final이므로 Spring 클래스 프록시를 만들 수 없고, `allOpen`(`plugin.spring`의 기반)과 `noArg`(`plugin.jpa`의 기반) 플러그인이 컴파일 결과를 변경
> - null 정보가 없는 Java 반환값은 플랫폼 타입 `String!`이고, JSpecify `@Nullable`, `@NullMarked`를 붙이면 `String?`, `String`으로 컴파일 시점 검사 대상
>
> | 항목 | C++17 | Kotlin | 비교 기준: Java 17 |
> | --- | --- | --- | --- |
> | 메서드 재정의 기본값 | 불가 (비가상), `virtual` 필요 | 불가 (final), `open` 필요 | 가능 |
> | 클래스 상속 기본값 | 가능, `final`로 금지 | 불가, `open`으로 허용 | 가능 |
> | 인자 없는 생성자 | 사용자 생성자 정의 시 없음 | 주 생성자에 매개변수가 있으면 없음 | 생성자 미작성 시 자동 생성 |
> | null 가능 표시 | 포인터 타입 전체 | 타입 `String?` | 어노테이션 `@Nullable` |
> | 테스트 | `classes_test.cpp` (검사 함수 2개) | `NullTest` 6개, `SpringPluginTest` 5개, `InteropTest` 4개 | Java 코드 5개 호출 |
>
> **다음 작업**: 그림 위쪽의 C++ 선언 3개와 Kotlin 선언 3개를 짝지은 뒤 2절의 javap 출력으로 확인하십시오.

![C++ 기본값과 Kotlin 기본값, Spring 플러그인 적용 결과, Java null 경계](../images/06-jvm-and-spring.svg)

## 1. Java 라이브러리 호출: 변환 코드 없는 직접 호출

**1-1. Kotlin은 JVM 바이트코드로 컴파일되므로 Java 클래스를 Kotlin 클래스와 같은 방식으로 호출합니다.** 6단계에서 사용하는 Spring Boot, JPA(Hibernate), Jackson은 Java 라이브러리입니다. [`JavaFromKotlin.kt`](../src/main/kotlin/lesson06/JavaFromKotlin.kt)는 JDK 클래스 2개와 이 모듈의 Java 클래스 2개를 호출합니다.

| Java 선언 | Kotlin 호출 코드 | 결과 (`InteropTest`) |
| --- | --- | --- |
| `LocalDate.of(2027, 3, 15).getDayOfWeek()` | `LocalDate.of(2027, 3, 15).dayOfWeek` | `MONDAY` |
| `TreeMap.put(k, v)`, `ceilingKey(x)` | `map[k] = v`, `map.ceilingKey(x)` | 키 `[10, 20, 30]`, x = 15에서 20 |
| `getName()`, `setName(String)` | `member.name`, `member.name = "kim"` | `"kim"` |
| `isActive()`, `setActive(boolean)` | `member.isActive`, `member.isActive = true` | `true` |
| `countValid(List<String>, Validator)` | `JavaTools.countValid(items) { it.length >= 3 }` | `["ab", "abc", "kotlin"]`에서 2 |
| `readFirstLine(Path) throws IOException` | `JavaTools.readFirstLine(path)`, `try` 없음 | 없는 파일은 NoSuchFileException 전달 |

**1-2. Kotlin은 Java의 checked exception 처리를 강제하지 않습니다.** Java 호출부는 `throws IOException` 메서드를 `try` 또는 `throws` 없이 호출하면 컴파일 오류입니다. Kotlin 호출부는 처리 없이 컴파일되고 예외는 호출부로 전달됩니다. Spring `@Transactional`의 기본 롤백 대상은 RuntimeException이므로 7단계 레슨 01에서 롤백 규칙을 확인합니다.

## 2. 기본 final과 Spring 프록시: allOpen

**2-1. C++ 멤버 함수와 Kotlin 메서드는 모두 재정의 불가가 기본값입니다.** C++ 비가상 함수는 기반 클래스 참조로 호출하면 기반 클래스 함수가 실행됩니다([`classes_test.cpp`](../src/test/cpp/lesson06/classes_test.cpp)의 `dispatch()`). Kotlin 메서드는 기본 final이고, `open` 없이 재정의하면 컴파일 오류입니다.

| 선언 | C++17 | Kotlin |
| --- | --- | --- |
| 재정의 허용 메서드 | `virtual std::string vname() const` | `open fun work()` |
| 재정의 | `std::string vname() const override` | `override fun work()` |
| 상속 금지 클래스 | `struct Sealed final` | `class PlainService` (기본) |
| 상속 허용 클래스 | `struct Base` (기본) | `open class`, `allOpen` 대상 |
| 상속 금지 클래스 상속 시 오류 | `base 'Sealed' is marked 'final'` | `This type is final, so it cannot be extended.` |

**2-2. Spring의 클래스 기반 프록시는 대상 클래스를 상속한 하위 클래스입니다.** `@Transactional` 메서드 호출 전후에 트랜잭션 코드를 실행하려면 하위 클래스가 해당 메서드를 재정의해야 합니다. [`SpringPluginTest.kt`](../src/test/kotlin/lesson06/SpringPluginTest.kt)의 `LoggingProxy`는 같은 구조를 직접 작성한 예제이며, `OpenedService`를 상속하고 `work()`를 재정의하여 `"proxy opened"`를 반환합니다.

**2-3. `allOpen` 플러그인은 지정한 어노테이션이 붙은 클래스와 메서드를 open으로 컴파일합니다.** 이 모듈은 Spring 의존성 없이 확인하기 위해 직접 만든 `@ProxyTarget`을 대상으로 지정했습니다. [`Proxies.kt`](../src/main/kotlin/lesson06/Proxies.kt)의 `PlainService`와 `OpenedService`는 어노테이션만 다릅니다.

```kotlin
// build.gradle.kts
allOpen {
    annotation("lesson06.ProxyTarget")
}
```

```text
public final class lesson06.PlainService {
  public lesson06.PlainService();
  public final java.lang.String work();
}
public class lesson06.OpenedService {
  public lesson06.OpenedService();
  public java.lang.String work();
}
```

위 출력은 `javap -p -cp build/classes/kotlin/main lesson06.PlainService lesson06.OpenedService`(JDK 17.0.14) 결과입니다.

**2-4. `plugin.spring`은 `allOpen`과 같은 artifact에 들어 있고 Spring 어노테이션 목록을 미리 지정합니다.** Gradle 캐시의 `kotlin-allopen-2.4.21` jar에는 `org.jetbrains.kotlin.plugin.allopen`과 `org.jetbrains.kotlin.plugin.spring` 플러그인 정의가 함께 있고, `kotlin-allopen-compiler-plugin-embeddable-2.4.21` jar에서 추출한 Spring 어노테이션은 아래 6개입니다. 대상 어노테이션을 메타 어노테이션으로 가진 어노테이션에도 적용되므로 `@Component`를 포함하는 `@Service`, `@Controller` 클래스도 open입니다. 이 모듈의 `@ServiceLike`(`@ProxyTarget` 포함) 클래스 `MetaOpenedService`로 같은 동작을 확인합니다.

| 어노테이션 | 패키지 |
| --- | --- |
| `@Component` | `org.springframework.stereotype` |
| `@Transactional` | `org.springframework.transaction.annotation` |
| `@Async` | `org.springframework.scheduling.annotation` |
| `@Cacheable` | `org.springframework.cache.annotation` |
| `@Validated` | `org.springframework.validation.annotation` |
| `@SpringBootTest` | `org.springframework.boot.test.context` |

## 3. 인자 없는 생성자: noArg와 JPA

**3-1. 사용자 정의 생성자만 있는 C++ `struct`와 매개변수 있는 주 생성자만 있는 Kotlin 클래스는 인자 없는 생성자가 없습니다.** C++ `WithCtor w;`는 `no matching constructor for initialization of 'WithCtor'` 컴파일 오류이고, `std::is_default_constructible_v<WithCtor>`는 false입니다. Kotlin `PlainSolve::class.java.getDeclaredConstructor()`는 NoSuchMethodException입니다. JPA는 인자 없는 생성자로 엔티티 객체를 만듭니다.

**3-2. `noArg` 플러그인은 지정 어노테이션 클래스에 인자 없는 생성자를 추가하고, 이 생성자는 프로퍼티 초기값을 실행하지 않습니다.** `Solve`의 `val memo: String = "없음"`은 인자 없는 생성자 경로에서 null입니다. 선언 타입이 non-null `String`이어도 필드 값 null이 그대로 반환됩니다.

```text
public final class lesson06.PlainSolve {
  public lesson06.PlainSolve(int, int);
  ...
}
public final class lesson06.Solve {
  public lesson06.Solve(int, int);
  ...
  public lesson06.Solve();
}
```

| 생성 방법 | `problemId` | `memo` |
| --- | --- | --- |
| `Solve(1000, 30)` | 1000 | `"없음"` |
| `Solve::class.java.getDeclaredConstructor().newInstance()` | 0 | null |

**3-3. `plugin.jpa`는 `noArg`와 같은 artifact에 들어 있습니다.** `kotlin-noarg-2.4.21` jar에는 `org.jetbrains.kotlin.plugin.noarg`와 `org.jetbrains.kotlin.plugin.jpa` 플러그인 정의가 함께 있고, `kotlin-noarg-compiler-plugin-embeddable-2.4.21` jar에는 `jakarta.persistence`, `javax.persistence` 패키지의 `Entity`, `Embeddable`, `MappedSuperclass`가 들어 있습니다.

**3-4. data class도 인자 없는 생성자와 매개변수 이름 정보가 없습니다.** `SolveDto::class.java.getDeclaredConstructor()`는 NoSuchMethodException이고, 생성자 매개변수의 `isNamePresent`는 false, 이름은 `arg0`입니다. JSON을 data class로 변환할 때 필요한 `jackson-module-kotlin`은 [6단계](../../stage-06-spring-boot/README.md) 레슨 03에서 확인합니다.

## 4. null 표시: 플랫폼 타입과 JSpecify

**4-1. 어노테이션 없는 Java 메서드의 반환 타입은 플랫폼 타입 `String!`입니다.** [`LegacyNames.java`](../src/main/java/lesson06/LegacyNames.java)의 `find(int id)`는 없는 id에 null을 반환합니다. Kotlin 컴파일러는 `String!`을 `String`과 `String?` 어느 쪽으로도 받도록 허용합니다. `String!`은 코드에 작성할 수 없고 오류 메시지에만 표시됩니다(`val k: Int = LegacyNames.find(1)` → `Initializer type mismatch: expected 'Int', actual 'String!'.`).

| 받는 코드 | 컴파일 | null 반환 시 결과 (`NullTest`) |
| --- | --- | --- |
| `val name: String = LegacyNames.find(99)` | 성공 | 대입 지점 NullPointerException, 메시지 `find(...) must not be null` |
| `val name = LegacyNames.find(99)` | 성공 | `name`은 null, `name.length` 호출 지점 NullPointerException |
| `val name: String? = LegacyNames.find(99)` | 성공 | `name`은 null, 이후 코드에 null 처리 강제 |

**4-2. Kotlin 컴파일러는 Java 경계에 null 검사 코드를 삽입합니다.** 플랫폼 타입 값을 `String`으로 받는 지점에는 `checkNotNullExpressionValue`, Kotlin 함수의 non-null 매개변수 시작 지점에는 `checkNotNullParameter` 호출이 들어갑니다. javac는 Kotlin의 null 정보를 검사하지 않으므로 [`NullFromJava.java`](../src/main/java/lesson06/NullFromJava.java)의 `NullBoundaryKt.greet(null)`은 컴파일됩니다.

| 검사 함수 | 삽입 위치 | 예외 메시지 |
| --- | --- | --- |
| `checkNotNullExpressionValue` | 플랫폼 타입 값을 non-null 타입으로 받는 지점 | `find(...) must not be null` |
| `checkNotNullParameter` | Kotlin 함수의 non-null 매개변수 시작 지점 | `Parameter specified as non-null is null: method lesson06.NullBoundaryKt.greet, parameter name` |

**4-3. JSpecify 어노테이션을 붙인 Java 코드는 Kotlin에서 컴파일 시점 검사 대상입니다.** 이 모듈은 `org.jspecify:jspecify:1.0.0`을 사용합니다. [`MarkedNames.java`](../src/main/java/lesson06/MarkedNames.java)는 클래스에 `@NullMarked`, `find` 반환 타입에 `@Nullable`을 붙였습니다. 아래 컴파일 오류는 임시 파일로 확인했습니다.

| Java 선언 | Kotlin에서 보이는 타입 | 잘못된 사용의 컴파일 결과 |
| --- | --- | --- |
| `@Nullable String find(int id)` | `String?` | `val m: String = MarkedNames.find(1)` → `Initializer type mismatch: expected 'String', actual 'String?'.` |
| `@Nullable String find(int id)` | `String?` | `MarkedNames.find(1).length` → `Only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type 'String?'.` |
| `@NullMarked` 범위의 `String findOrEmpty(int id)` | `String` | `val name: String = MarkedNames.findOrEmpty(99)` 컴파일 성공 |
| 어노테이션 없음 (`LegacyNames.find`) | `String!` | 검사 없음 |

**4-4. C++ 포인터와 참조에는 null 가능 여부 정보가 없습니다.** C++ 함수 `const char* find(int id)`의 반환값은 항상 `nullptr` 가능성이 있고 검사는 호출부 코드 리뷰와 테스트로만 확인합니다. Kotlin과 JSpecify는 같은 정보를 타입에 기록하여 컴파일러가 검사합니다.

## 5. 6단계 연결: Kotlin 전용 Spring 설정 3가지

**5-1. [6단계 README](../../stage-06-spring-boot/README.md)의 Kotlin 전용 설정 3가지와 null 표시 확인 항목은 이 레슨의 2~4절과 아래와 같이 연결됩니다.**

| 6단계 설정 | 해결하는 문제 | 이 레슨 근거 |
| --- | --- | --- |
| `kotlin("plugin.spring")` | 기본 final 클래스의 프록시 생성 불가 | 2절, `SpringPluginTest` 3개 |
| `kotlin("plugin.jpa")` | 엔티티의 인자 없는 생성자 없음 | 3절, `SpringPluginTest` 1개 |
| `jackson-module-kotlin` | data class의 인자 없는 생성자, 매개변수 이름 정보 없음 | 3-4절, `SpringPluginTest` 1개 |
| Java API의 null 어노테이션 확인 | 어노테이션 없는 반환값은 플랫폼 타입 | 4절, `NullTest` 6개, 6단계 프로젝트 생성 후 Spring 의존성의 어노테이션 패키지 확인 |

**5-2. JPA 엔티티는 `plugin.jpa` 외에 `allOpen` 설정이 추가로 필요합니다.** 지연 로딩 프록시도 엔티티 하위 클래스이고, `plugin.spring` 대상에는 `@Entity`가 없습니다. 설정 방법은 6단계 README 3-2절에 있습니다.

## 6. C++과 Kotlin 코드 비교: 재정의 허용 선언과 프록시

**6-1. C++은 [`classes.hpp`](../src/main/cpp/lesson06/classes.hpp)의 가상 함수 재정의, Kotlin은 `allOpen` 대상 클래스의 하위 클래스 프록시입니다.** 두 코드 모두 기반 타입 참조로 호출하면 하위 클래스 함수가 실행됩니다.

```cpp
struct Base {
    std::string name() const { return "base"; }
    virtual std::string vname() const { return "base"; }
    virtual ~Base() = default;
};

struct Derived : Base {
    std::string name() const { return "derived"; }  // 재정의 아님, 이름 가림
    std::string vname() const override { return "derived"; }
};

const Base& b = d;  // b.name() "base", b.vname() "derived"
```

```kotlin
@ProxyTarget
class OpenedService {
    fun work(): String = "opened"
}

private class LoggingProxy : OpenedService() {
    override fun work(): String = "proxy " + super.work()
}

val service: OpenedService = LoggingProxy()  // service.work() "proxy opened"
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 재정의 허용 표시 | 메서드마다 `virtual` | 클래스 어노테이션 1개 (`allOpen`), 또는 `open` |
| 재정의 표시 | `override` (선택, 권장) | `override` (필수) |
| 재정의 허용 없이 같은 이름 선언 | 이름 가림, 기반 참조 호출 시 기반 함수 | `OpenedService` 하위 클래스에서 컴파일 오류 `'work' hides member of supertype 'OpenedService' and needs an 'override' modifier.` |
| 상위 함수 호출 | `Base::vname()` | `super.work()` |

## 7. 예제 코드와 테스트

| 파일 | 내용 |
| --- | --- |
| [`lesson06/classes.hpp`](../src/main/cpp/lesson06/classes.hpp) | C++ 가상 함수, `final`, 기본 생성자 유무 |
| [`lesson06/classes_test.cpp`](../src/test/cpp/lesson06/classes_test.cpp) | C++ 검사 함수 2개 |
| [`LegacyNames.java`](../src/main/java/lesson06/LegacyNames.java), [`MarkedNames.java`](../src/main/java/lesson06/MarkedNames.java), [`NullFromJava.java`](../src/main/java/lesson06/NullFromJava.java) | null 표시 없는 Java, JSpecify Java, Java에서 Kotlin 호출 |
| [`Member.java`](../src/main/java/lesson06/Member.java), [`JavaTools.java`](../src/main/java/lesson06/JavaTools.java) | getter, setter, 함수형 인터페이스, checked exception |
| [`NullBoundary.kt`](../src/main/kotlin/lesson06/NullBoundary.kt), [`JavaFromKotlin.kt`](../src/main/kotlin/lesson06/JavaFromKotlin.kt) | Kotlin에서 Java 호출 |
| [`Proxies.kt`](../src/main/kotlin/lesson06/Proxies.kt) | `allOpen`, `noArg` 대상 어노테이션과 클래스 |
| [`NullTest.kt`](../src/test/kotlin/lesson06/NullTest.kt), [`SpringPluginTest.kt`](../src/test/kotlin/lesson06/SpringPluginTest.kt), [`InteropTest.kt`](../src/test/kotlin/lesson06/InteropTest.kt) | Kotlin 테스트 15개 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lesson06.*"
```

## 8. 퀴즈

**Q1.** 테스트 코드에 Kotlin `class Sub : PlainService()`와 C++ `struct Sub : Sealed {};`를 작성하면 각각 컴파일됩니까?

<details><summary>정답</summary>

둘 다 컴파일되지 않습니다. Kotlin 오류는 `This type is final, so it cannot be extended.`, C++ 오류는 `base 'Sealed' is marked 'final'`입니다. Kotlin은 기본값이 final이고 C++은 `final` 키워드를 붙인 경우에만 상속을 금지합니다.

</details>

**Q2.** `Solve::class.java.getDeclaredConstructor().newInstance()`로 만든 객체의 `problemId`와 `memo`는 무엇입니까?

<details><summary>정답</summary>

`problemId`는 0, `memo`는 null입니다. `noArg` 생성자는 필드를 JVM 기본값(0, null)으로 유지하고 프로퍼티 초기값 `"없음"`을 실행하지 않습니다.

</details>

**Q3.** `val name: String = LegacyNames.find(99)`를 실행하면 어떤 결과가 나옵니까?

<details><summary>정답</summary>

대입 지점에서 NullPointerException이 발생하고 메시지는 `find(...) must not be null`입니다. 컴파일러가 플랫폼 타입 값을 `String`으로 받는 지점에 `checkNotNullExpressionValue`를 삽입하기 때문입니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| open이 아닌 Kotlin 클래스를 상속하는 프록시 작성 | `This type is final, so it cannot be extended.` | `open` 또는 `allOpen` 대상 어노테이션 |
| C++ 비가상 함수를 하위 클래스에서 같은 이름으로 선언 | 기반 참조 호출 시 기반 함수 실행 (`b.name()` → `"base"`) | `virtual`, `override` |
| `noArg` 생성 객체의 프로퍼티 초기값 기대 | non-null `String` 프로퍼티에 null | 인자 없는 생성자 경로를 테스트로 확인 |
| 플랫폼 타입 반환값을 추론 변수에 저장 후 사용 | 사용 지점 NullPointerException, 원인 위치와 예외 위치 불일치 | 받는 변수를 `String?`로 선언 |
| Java 리스트 원소의 null 가능성 무시 | `map { it.length }`에서 NullPointerException | `it?.length ?: -1` |
| `@NullMarked`를 Java 코드의 null 반환 차단 기능으로 간주 | javac는 Java 본문을 검사하지 않음 | Java 코드 리뷰와 테스트 |

## 10. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| `@ServiceLike`를 붙인 클래스의 프록시 작성 | `MetaOpenedService` 상속, `work()` 재정의 | `work()` 호출 | `"proxy meta"` |
| `MarkedNames.findAll` Java 작성 | 반환 타입 `List<@Nullable String>`, 없는 id는 null 원소 | `listOf(1, 99)` | Kotlin 원소 타입 `String?`, `filterNotNull()` 결과 `["kim"]` |
| C++ `WithCtor`에 기본 생성자 추가 | `WithCtor() : id(0) {}` 추가 후 타입 특성 확인 | `std::is_default_constructible_v<WithCtor>` | true |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 3개 작성, `SpringPluginTest`, `NullTest`, `classes_test.cpp`에 테스트 추가 | 2027-03-21 | 학습자 |
| [6단계 Spring Boot](../../stage-06-spring-boot/README.md) 프로젝트 생성, 빌드 파일의 `plugin.spring`, `plugin.jpa` 확인 | 2027-03-22 | 학습자 |
