package User;

import library.BookMenu;
import library.LibrarySetup;

import java.util.Scanner;

// 프로그램의 시작 및 전체 메뉴를 관리하는 클래스
public class Main {

    public static void main(String[] args) {

        // 회원 정보 관리 및 로그인 객체 생성
        UserRepository repository = new UserRepository();
        Login login = new Login(repository);

        // Login 클래스의 Scanner 공유
        Scanner scanner = login.getScanner();

        // 도서 관리 시스템 초기화
        BookMenu bookMenu = new BookMenu(
                scanner, LibrarySetup.createLibrary()
        );

        // 프로그램 종료 전까지 메인 메뉴 반복
        while (true) {

            System.out.println("\n======================");
            System.out.println("     도서 관리 시스템");
            System.out.println("======================");
            System.out.println("1. 로그인");
            System.out.println("2. 회원가입");
            System.out.println("3. 종료");
            System.out.print("메뉴 선택: ");

            // 사용자 메뉴 선택 입력
            String choice = scanner.nextLine();

            // 선택한 메뉴에 따라 기능 실행
            switch (choice) {

                case "1":
                    // 로그인 실행
                    User loginUser = login.login();

                    // 로그인 성공 시 도서 관리 메뉴 실행
                    if (loginUser != null) {
                        bookMenu.run(
                                loginUser.getId(),
                                loginUser.getName()
                        );

                        System.out.println("로그아웃되었습니다.");
                    }
                    break;

                case "2":
                    // 회원가입 실행
                    login.signUp();
                    break;

                case "3":
                    // 프로그램 종료
                    System.out.println("프로그램을 종료합니다.");
                    return;

                default:
                    // 잘못된 메뉴 입력 처리
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }
}