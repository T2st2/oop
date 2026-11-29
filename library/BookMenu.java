package library;

import java.math.BigDecimal; // 부동 소수점 오차 없이 정확한 계산 위해 필요
import java.time.LocalDate; // 날짜를 다루기 위해 필요
import java.time.format.DateTimeParseException; // 날짜 입력 오류 시 필요한 예외 클래스 위해 필요
import java.util.List; // <제네릭 문법> 위해 필요
import java.util.Optional; // 빈 값을 안전하게 처리하기 위해 필요 (현 프로그램에서는 없어도 치명적이지 않음)
import java.util.Scanner; // 입력 위해 필요

public final class BookMenu {
    private final Scanner input;
    private final LibraryService library;

    public BookMenu(Scanner input, LibraryService library) {
        this.input = input;
        this.library = library;
    }

    public void runWithTemporaryMember() {
        String memberId = readText("임시 회원 ID: ");
        run(memberId, memberId); // 현재 멤버ID로 memberName을 대체하여 사용하고 있으므로 회원 정보를 넣는다면 이 메소드는 필요 없어짐.
    }

    public void run(String memberId, String memberName) {
        System.out.println(memberName + "님, 반갑습니다.");
        if (library.isCatalogEmpty()) {
            System.out.println("등록된 도서가 없습니다. LibrarySetup에 도서를 추가하세요."); // 도서를 현재 25권 추가해 두었으므로 오류 발생하지 않는 이상 필요 없음.
        }

        while (true) { // 메인 메뉴
            System.out.println("\n1. 도서 검색  2. 대출  3. 반납  4. 연체료 확인  0. 종료");
            switch (readChoice("메뉴 번호: ", 4)) {
                case 1 -> searchBooks();
                case 2 -> borrowBook(memberId);
                case 3 -> returnBook(memberId);
                case 4 -> estimateFee();
                case 0 -> {
                    return;
                }
            }
        }
    }

    private void searchBooks() { // 책 검색 메뉴
        System.out.println("1. 제목  2. 카테고리  3. 출판사  0. 뒤로");
        int choice = readChoice("검색 방식: ", 3);
        if (choice == 0) {
            return;
        }
        List<BookSearch> methods = List.of(new TitleSearch(), new CategorySearch(), new PublisherSearch()); // 검색방식 객체 3가지를 한번에 관리
        BookSearch search = methods.get(choice - 1);
        List<Book> matches = library.search(search, readText("검색어: "));
        if (matches.isEmpty()) {
            System.out.println("검색 결과가 없습니다.");
        }
        printBooks(matches);
    }

    private void borrowBook(String memberId) { // 책 대여
        if (!showLoanPeriodStatus()) {
            return;
        }
        while (true) {
            Book book = pickBook();
            if (book == null) {
                return;
            }
            Loan loan = library.borrow(memberId, book, LocalDate.now());
            if (loan == null) {
                System.out.println("이미 대출 중인 도서입니다. 다른 제목을 입력하세요.");
                continue;
            }
            System.out.printf("'%s' 대출 완료. 반납 예정일은 %s입니다.%n", book.title(), loan.dueOn());
            return;
        }
    }

    private void returnBook(String memberId) { // 책 반납
        List<Loan> loans = library.activeLoans(memberId);
        if (loans.isEmpty()) {
            System.out.println("반납할 도서가 없습니다.");
            return;
        }
        for (int index = 0; index < loans.size(); index++) {
            Loan loan = loans.get(index);
            System.out.printf("%d. %s (반납 예정일 %s)%n", index + 1, loan.book().description(), loan.dueOn());
        }
        int choice = readChoice("반납할 번호 (0. 뒤로): ", loans.size()); //
        if (choice != 0) {
            Loan loan = loans.get(choice - 1);
            LocalDate returnedOn = LocalDate.now();
            Optional<BigDecimal> fee = library.returnBook(memberId, loan, returnedOn);
            System.out.println("'" + loan.book().title() + "' 반납 완료.");
            printFee(fee);
        }
    }

    private void estimateFee() { // 연체로 계산
        if (!showLoanPeriodStatus()) {
            return;
        }
        Book book = pickBook();
        if (book == null) {
            return;
        }
        LocalDate borrowedOn = readDate("대출일 (YYYY-MM-DD): ");
        LocalDate returnedOn = readDate("반납일 (YYYY-MM-DD): ");
        while (returnedOn.isBefore(borrowedOn)) {
            System.out.println("반납일은 대출일과 같거나 그 이후여야 합니다.");
            returnedOn = readDate("반납일 (YYYY-MM-DD): ");
        }
        LocalDate dueOn = library.dueDateFor(borrowedOn);
        System.out.println("반납 예정일은 " + dueOn + "입니다.");
        printFee(library.calculateLateFee(book, dueOn, returnedOn));
    }

    private Book pickBook() { // 도서 제목 확인
        BookSearch byTitle = new TitleSearch(); // TitleSearch 자식 클래스 객체 생성 후 BookSearch 부모 클래스(추상 클래스) 타입 참조
        while (true) {
            String title = readText("도서 제목 (0. 뒤로): ");
            if (title.equals("0")) {
                return null;
            }
            List<Book> matches = library.search(byTitle, title);
            if (matches.isEmpty()) {
                System.out.println("해당 도서가 없습니다. 제목을 다시 입력하세요.");
                continue;
            }
            if (matches.size() == 1) { // 검색 결과 1건인 경우 바로 리턴
                return matches.get(0);
            }
            printBooks(matches); // 검색 결과 2건 이상이면 추가 선택
            int choice = readChoice("도서 번호 (0. 제목 다시 입력): ", matches.size());
            if (choice != 0) {
                return matches.get(choice - 1);
            }
        }
    }

    private void printBooks(List<Book> books) { // 책 상태 정보 출력
        for (int index = 0; index < books.size(); index++) {
            Book book = books.get(index);
            String status = library.isAvailable(book) ? "대출 가능" : "대출 중"; // 조건식 ? 참일때 : 거짓일때;
            System.out.printf("%d. %s — %s%n", index + 1, book.description(), status); // 도서 번호, 도서, 대출 가능 여부 출력
        }
    }

    private boolean showLoanPeriodStatus() { // 대출 기간이 NULL인지 확인
        if (library.hasLoanPeriod()) {
            return true;
        }
        System.out.println("LibrarySetup의 LOAN_PERIOD_DAYS에 대출 기간을 입력하세요."); // 대출 기간은 최대 7일로 설정
        return false;
    }

    private void printFee(Optional<BigDecimal> fee) { // 연체료 출력
        if (fee.isPresent()) {
            System.out.println("연체료 " + fee.get().toPlainString() + "원");
        } else {
            System.out.println("연체료를 계산하려면 LibrarySetup의 DAILY_LATE_RATE를 입력하세요."); // 0.007(0.7%) 값 입력되어 있음
        }
    }

    private String readText(String prompt) { // 문자열 입력받는 메소드
        while (true) {
            System.out.print(prompt);
            String text = input.nextLine().strip();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("값을 입력하세요.");
        }
    }

    private int readChoice(String prompt, int max) { // 메뉴 번호 입력받는 메소드
        while (true) {
            try {
                int choice = Integer.parseInt(readText(prompt));
                if (choice >= 0 && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // 문자를 입력했을 때도 같은 안내를 표시합니다. (추가 구현 X)
            }
            System.out.printf("0부터 %d까지의 번호를 입력하세요.%n", max);
        }
    }

    private LocalDate readDate(String prompt) { // 날짜 입력받는 메소드
        while (true) {
            String text = readText(prompt);
            if (text.length() == 10) {
                try {
                    return LocalDate.parse(text);
                } catch (DateTimeParseException e) {
                    // 날짜 형식이나 달력상 날짜가 잘못된 경우 아래 안내를 표시합니다. (추가 구현 X)
                }
            }
            System.out.println("실제 날짜를 YYYY-MM-DD 형식으로 입력하세요.");
        }
    }
}
