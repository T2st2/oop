package User;

// User 클래스를 상속받는 일반 회원 클래스
public class Member extends User {

    // 부모 클래스의 생성자를 호출하여 회원 정보 초기화
    public Member(String id, String password, String name) {
        super(id, password, name);
    }

    // 부모 클래스의 메소드를 재정의하여 회원 유형 출력
    @Override
    public void showUserType() {
        System.out.println("일반 회원입니다.");
    }
}