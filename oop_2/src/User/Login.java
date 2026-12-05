package User;

import java.util.Scanner;

// 회원가입 및 로그인 기능을 담당하는 클래스
public class Login {

    private UserRepository repository; // 회원 정보 관리
    private Scanner scanner; // 사용자 입력 처리

    // 생성자
    public Login(UserRepository repository) {
        this.repository = repository;
        this.scanner = new Scanner(System.in);
    }

    // 회원가입
    public void signUp() {

        System.out.println("\n===== 회원가입 =====");

        // 회원 정보 입력
        System.out.print("아이디: ");
        String id = scanner.nextLine();

        System.out.print("비밀번호: ");
        String password = scanner.nextLine();

        System.out.print("이름: ");
        String name = scanner.nextLine();

        // 새로운 회원 객체 생성
        User member = new Member(id, password, name);

        // 아이디 중복 확인 및 회원 정보 저장
        if (repository.addUser(member)) {
            System.out.println("회원가입이 완료되었습니다.");
        } else {
            System.out.println("이미 존재하는 아이디입니다.");
        }
    }

    // 로그인
    public User login() {

        System.out.println("\n===== 로그인 =====");

        // 아이디와 비밀번호 입력
        System.out.print("아이디: ");
        String id = scanner.nextLine();

        System.out.print("비밀번호: ");
        String password = scanner.nextLine();

        // 입력한 정보와 일치하는 회원 검색
        User user = repository.findUser(id, password);

        // 로그인 성공 시 회원 객체 반환
        if (user != null) {
            System.out.println("로그인 성공!");
            return user;
        }

        // 로그인 실패 시 null 반환
        System.out.println("아이디 또는 비밀번호가 잘못되었습니다.");
        return null;
    }

    // 다른 클래스에서 Scanner를 사용할 수 있도록 반환
    public Scanner getScanner() {
        return scanner;
    }
}