package User;

import java.io.IOException; // 파일 입출력 예외 처리
import java.io.UncheckedIOException; // 입출력 예외를 실행 중 예외로 변환
import java.nio.charset.StandardCharsets; // UTF-8 문자 인코딩 설정
import java.nio.file.Files; // 파일 읽기, 쓰기 및 존재 여부 확인
import java.nio.file.Path; // 파일 경로 지정

import java.security.GeneralSecurityException; // 보안 관련 예외 처리
import java.security.MessageDigest; // 비밀번호 해시값 비교
import java.security.SecureRandom; // 보안성이 높은 무작위 솔트 생성

import java.util.ArrayList; // 회원 목록 관리
import java.util.Base64; // 바이트 배열과 문자열 간 변환
import java.util.Properties; // 회원 정보를 키와 값 형태로 관리

import javax.crypto.SecretKeyFactory; // 비밀번호 해시 생성
import javax.crypto.spec.PBEKeySpec; // 비밀번호 해시 생성에 필요한 조건 설정

// 회원 정보의 저장, 조회 및 비밀번호 보안을 담당하는 클래스
public class UserRepository {

    private static final Path FILE = Path.of("members.properties"); // 회원 정보 저장 파일
    private final ArrayList<User> users = new ArrayList<>(); // 회원 목록

    // 생성자 호출 시 기존 회원 정보 불러오기
    public UserRepository() {
        loadUsers();
    }

    // 새로운 회원 등록
    public boolean addUser(User user) {

        // 아이디 중복 확인
        for (User u : users) {
            if (u.getId().equals(user.getId())) {
                return false;
            }
        }

        // 비밀번호 원문 대신 솔트와 해시를 보관합니다.
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String passwordHash = Base64.getEncoder().encodeToString(salt)
                + ":" + hash(user.getPassword(), salt);

        // 회원 목록에 추가하고 파일에 저장
        users.add(new Member(user.getId(), passwordHash, user.getName()));
        saveUsers();
        return true;
    }

    // 아이디와 비밀번호가 일치하는 회원 검색
    public User findUser(String id, String password) {
        for (User user : users) {
            if (user.getId().equals(id)) {

                // 저장된 솔트와 해시값 분리
                String[] parts = user.getPassword().split(":", 2);
                byte[] salt = Base64.getDecoder().decode(parts[0]);

                // 입력한 비밀번호의 해시값 생성
                String candidate = hash(password, salt);

                // 저장된 해시값과 입력한 비밀번호의 해시값 비교
                if (MessageDigest.isEqual(
                        Base64.getDecoder().decode(parts[1]),
                        Base64.getDecoder().decode(candidate))) {
                    return user;
                }
            }
        }

        // 일치하는 회원이 없으면 null 반환
        return null;
    }

    // 파일에 저장된 회원 정보 불러오기
    private void loadUsers() {

        // 저장 파일이 없으면 메소드 종료
        if (Files.notExists(FILE)) {
            return;
        }

        Properties data = new Properties();

        // 파일을 읽어 회원 목록에 추가
        try (var reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            data.load(reader);
            for (String id : data.stringPropertyNames()) {
                String[] fields = data.getProperty(id).split("\t", 2);
                users.add(new Member(id, fields[0], fields[1]));
            }
        } catch (IOException e) {
            // 파일 읽기 오류 처리
            throw new UncheckedIOException("회원 정보를 불러오지 못했습니다.", e);
        }
    }

    // 회원 정보를 파일에 저장
    private void saveUsers() {
        Properties data = new Properties();

        // 아이디를 기준으로 비밀번호 정보와 이름 저장
        for (User user : users) {
            data.setProperty(user.getId(), user.getPassword() + "\t" + user.getName());
        }

        // 회원 정보를 파일에 기록
        try (var writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
            data.store(writer, "Library members");
        } catch (IOException e) {
            // 파일 저장 오류 처리
            throw new UncheckedIOException("회원 정보를 저장하지 못했습니다.", e);
        }
    }

    // 비밀번호를 해시값으로 변환하는 메소드
    private String hash(String password, byte[] salt) {

        // 해시 반복 횟수 60만 회, 결과 길이 256비트 설정
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);

        try {
            // PBKDF2 알고리즘을 이용한 비밀번호 해시 생성
            byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();

            // 해시값을 문자열로 변환하여 반환
            return Base64.getEncoder().encodeToString(result);
        } catch (GeneralSecurityException e) {
            // 비밀번호 처리 오류 대응
            throw new IllegalStateException("비밀번호 처리에 실패했습니다.", e);
        } finally {
            // 사용한 비밀번호 데이터 제거
            spec.clearPassword();
        }
    }
}