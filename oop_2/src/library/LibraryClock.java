package library;

import java.io.IOException; // 파일 입출력 예외 처리
import java.nio.charset.StandardCharsets; // UTF-8 문자 인코딩 설정
import java.nio.file.AtomicMoveNotSupportedException; // 원자적 파일 이동 미지원 예외 처리
import java.nio.file.Files; // 파일 생성, 읽기, 쓰기 및 삭제
import java.nio.file.Path; // 파일 경로 관리
import java.nio.file.StandardCopyOption; // 파일 이동 및 덮어쓰기 옵션 설정
import java.time.LocalDate; // 날짜 관리
import java.time.temporal.ChronoUnit; // 날짜 이동 단위 및 날짜 차이 계산

// 시연용 가상 날짜를 관리합니다. 실제 컴퓨터의 날짜는 변경하지 않습니다.
public final class LibraryClock {

    private final Path file = Path.of("clock.properties").toAbsolutePath(); // 가상 날짜 저장 파일 경로
    private long offsetDays; // 실제 날짜로부터 이동한 일수

    // 생성자 호출 시 저장된 날짜 이동 값 불러오기
    public LibraryClock() {

        // 저장 파일이 없으면 생성자 종료
        if (Files.notExists(file)) {
            return;
        }

        try {
            // 파일에 저장된 날짜 이동 값 읽기
            offsetDays = Long.parseLong(Files.readString(file, StandardCharsets.UTF_8).strip());

            // 잘못된 날짜 이동 값 확인
            if (offsetDays < 0) {
                throw new IllegalArgumentException("날짜 이동 값은 0 이상이어야 합니다.");
            }

            today(); // 저장된 값으로 날짜를 만들 수 있는지 검증합니다.
        } catch (IOException | RuntimeException e) {
            // 가상 날짜 파일 관련 오류 처리
            throw new IllegalStateException("가상 날짜 파일을 확인하세요: " + file, e);
        }
    }

    // 실제 날짜에 이동 일수를 더하여 현재 가상 날짜 반환
    public LocalDate today() {
        return LocalDate.now().plusDays(offsetDays);
    }

    // 가상 날짜를 1주, 1개월, 1년 단위로 이동
    public void advance(ChronoUnit unit) throws IOException {

        // 지원하는 날짜 이동 단위인지 확인
        if (unit != ChronoUnit.WEEKS && unit != ChronoUnit.MONTHS && unit != ChronoUnit.YEARS) {
            throw new IllegalArgumentException("지원하지 않는 시간 이동 단위입니다.");
        }

        LocalDate realToday = LocalDate.now(); // 실제 현재 날짜
        LocalDate next = realToday.plusDays(offsetDays).plus(1, unit); // 이동 후 가상 날짜

        // 실제 날짜와 이동 후 가상 날짜의 차이 계산
        long newOffset = ChronoUnit.DAYS.between(realToday, next);

        // 변경된 날짜 이동 값 저장 및 갱신
        save(newOffset);
        offsetDays = newOffset;
    }

    // 날짜 이동 값을 파일에 저장
    private void save(long newOffset) throws IOException {

        // 안전한 파일 저장을 위한 임시 파일 생성
        Path temp = Files.createTempFile(file.getParent(), "clock-", ".tmp");

        try {
            // 임시 파일에 날짜 이동 값 기록
            Files.writeString(temp, Long.toString(newOffset), StandardCharsets.UTF_8);

            try {
                // 임시 파일을 기존 저장 파일로 안전하게 교체
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                // 원자적 파일 이동을 지원하지 않으면 일반 이동 방식 사용
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            // 남아 있는 임시 파일 삭제
            Files.deleteIfExists(temp);
        }
    }
}