package User;

// 회원의 공통 속성과 기능을 정의하는 추상 클래스
public abstract class User {

    // 회원 정보 은닉
    private String id;
    private String password;
    private String name;

    // 생성자를 통한 회원 정보 초기화
    public User(String id, String password, String name) {
        this.id = id;
        this.password = password;
        this.name = name;
    }

    // 은닉된 데이터에 접근하기 위한 Getter
    public String getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    // 하위 클래스에서 구현해야 하는 회원 유형 출력 메소드
    public abstract void showUserType();
}