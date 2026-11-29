package lesson06;

// 레슨 06: getter, setter 규칙을 따르는 Java 클래스, Kotlin에서는 프로퍼티로 접근
public class Member {
    private String name = "";
    private boolean active;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
