package library;

import java.io.IOException; // 파일 입출력 예외 처리
import java.io.UncheckedIOException; // 입출력 예외를 실행 중 예외로 변환
import java.nio.charset.StandardCharsets; // UTF-8 문자 인코딩 설정
import java.nio.file.AtomicMoveNotSupportedException; // 원자적 파일 이동 미지원 예외 처리
import java.nio.file.Files; // 파일 생성, 읽기, 쓰기 및 삭제
import java.nio.file.Path; // 파일 경로 관리
import java.nio.file.StandardCopyOption; // 파일 이동 및 덮어쓰기 옵션 설정
import java.time.LocalDate; // 대출 및 반납 날짜 관리
import java.util.ArrayList; // 대출 기록 목록 생성
import java.util.HashSet; // 중복 대출 확인
import java.util.List; // 도서 및 대출 기록 목록 관리
import java.util.Properties; // 데이터를 키와 값 형태로 관리
import java.util.Set; // 중복을 허용하지 않는 데이터 관리

// 대출 및 반납 기록의 파일 입출력을 담당합니다.
final class LoanRepository {

    private final Path file; // 대출 기록 저장 파일 경로

    // 생성자를 통해 파일 경로 초기화
    LoanRepository(Path file) {
        this.file = file.toAbsolutePath();
    }

    // 파일에 저장된 대출 기록 불러오기
    List<Loan> load(List<Book> books) {
        List<Loan> loans = new ArrayList<>();

        // 저장 파일이 없으면 빈 대출 목록 반환
        if (Files.notExists(file)) {
            return loans;
        }

        Properties data = new Properties();

        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            data.load(reader);

            // 저장된 대출 기록 개수 확인 및 검증
            int count = Integer.parseInt(required(data, "count"));
            if (count < 0 || count > data.size() / 7) {
                throw new IllegalArgumentException("대출 기록 개수가 올바르지 않습니다.");
            }

            // 현재 대출 중인 도서의 중복 확인을 위한 집합
            Set<Book> openBooks = new HashSet<>();

            // 저장된 대출 기록을 순서대로 불러오기
            for (int i = 0; i < count; i++) {
                String key = "loan." + i + ".";

                // 저장된 도서 정보 불러오기
                String title = required(data, key + "title");
                String category = required(data, key + "category");
                String publisher = required(data, key + "publisher");

                // 저장된 도서 정보를 현재 목록의 실제 Book 객체와 연결합니다.
                List<Book> matches = books.stream()
                        .filter(book -> book.title().equals(title)
                                && book.category().equals(category)
                                && book.publisher().equals(publisher))
                        .toList();

                // 일치하는 도서가 정확히 하나인지 확인
                if (matches.size() != 1) {
                    throw new IllegalArgumentException("도서를 식별할 수 없습니다: " + title);
                }

                Book book = matches.get(0);

                // 회원 아이디와 대출 및 반납 날짜 불러오기
                String memberId = required(data, key + "memberId");
                LocalDate borrowedOn = LocalDate.parse(required(data, key + "borrowedOn"));
                LocalDate dueOn = LocalDate.parse(required(data, key + "dueOn"));
                String returnedOn = required(data, key + "returnedOn");

                // 반납 예정일이 올바른지 확인
                if (dueOn.isBefore(borrowedOn)) {
                    throw new IllegalArgumentException("반납 예정일이 대출일보다 빠릅니다.");
                }

                // 대출 객체 생성
                Loan loan = new Loan(memberId, book, borrowedOn, dueOn);

                // 반납 기록 복원 또는 중복 대출 확인
                if (!returnedOn.isEmpty()) {
                    loan = loan.returnOn(LocalDate.parse(returnedOn));
                } else if (!openBooks.add(book)) {
                    throw new IllegalArgumentException("중복 대출 기록: " + title);
                }

                // 대출 목록에 추가
                loans.add(loan);
            }

            // 불러온 대출 기록 반환
            return loans;

        } catch (IOException e) {
            // 파일 읽기 오류 처리
            throw new UncheckedIOException("대출 기록을 불러오지 못했습니다: " + file, e);
        } catch (RuntimeException e) {
            // 잘못된 대출 기록 데이터 처리
            throw new IllegalStateException("대출 기록 파일을 확인하세요: " + file, e);
        }
    }

    // 대출 및 반납 기록을 파일에 저장
    void save(List<Loan> loans) {
        Properties data = new Properties();

        // 전체 대출 기록 개수 저장
        data.setProperty("count", Integer.toString(loans.size()));

        // 각 대출 기록의 상세 정보 저장
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            String key = "loan." + i + ".";

            data.setProperty(key + "memberId", loan.memberId()); // 회원 아이디
            data.setProperty(key + "title", loan.book().title()); // 도서 제목
            data.setProperty(key + "category", loan.book().category()); // 도서 분류
            data.setProperty(key + "publisher", loan.book().publisher()); // 출판사
            data.setProperty(key + "borrowedOn", loan.borrowedOn().toString()); // 대출일
            data.setProperty(key + "dueOn", loan.dueOn().toString()); // 반납 예정일
            data.setProperty(key + "returnedOn", loan.isOpen() ? "" : loan.returnedOn().toString()); // 실제 반납일
        }

        // 임시 파일에 먼저 저장하여 기존 파일이 중간에 잘리는 위험을 줄입니다.
        Path temp = null;

        try {
            // 임시 파일 생성
            temp = Files.createTempFile(file.getParent(), "loans-", ".tmp");

            // 임시 파일에 대출 기록 저장
            try (var writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                data.store(writer, "Library loan records");
            }

            try {
                // 임시 파일을 기존 저장 파일로 교체
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                // 원자적 파일 이동을 지원하지 않으면 일반 이동 방식 사용
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            // 파일 저장 오류 처리
            throw new UncheckedIOException("대출 기록을 저장하지 못했습니다: " + file, e);
        } finally {
            // 남아 있는 임시 파일 삭제
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                    // 임시 파일 정리 실패가 원래 오류를 가리지 않게 합니다.
                }
            }
        }
    }

    // 필수 데이터의 존재 여부 확인
    private String required(Properties data, String key) {
        String value = data.getProperty(key);

        // 필수 항목이 누락된 경우 예외 발생
        if (value == null) {
            throw new IllegalArgumentException("누락된 항목: " + key);
        }

        return value;
    }
}