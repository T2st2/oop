package library;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class Main { // Main 함수를 다른 클래스에서 상속받지 않게 하기 위한 코드 (현재로는 없어도 정상 동작)
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) { // 사용자 입력 담당 새 객체 생성, 혹시모를 예외 처리하기 위한 try-catch 사용, 오류 방지 UTF-8 입력 사용
            BookMenu menu = new BookMenu(input, LibrarySetup.createLibrary()); // 도서 관리 담당 새 객체 생성
            // TODO 회원 기능 연동 시 로그인 성공 후 menu.run(memberId, memberName)을 호출하세요.
            menu.runWithTemporaryMember(); //BookMenu의 메소드 실행
        } catch (NoSuchElementException e) { // 받아올 값이 없는 특수 케이스 예외 발생
            System.out.println("\n입력이 종료되었습니다.");
        }
    }
}
