package library;

import java.util.List;
import java.util.Locale;

// 검색 절차를 상속하고, 각 하위 클래스가 일치 조건을 구현합니다.
public abstract class BookSearch { // 추상 클래스 생성(객체 생성 불가, 각 검색 클래스(자식 클래스) 객체 참조)
    public final List<Book> search(List<Book> books, String keyword) {
        return books.stream().filter(book -> matches(book, keyword)).toList(); // 책이 검색 키워드와 맞는지 확인, 조건에 맞는 도서 간추려서 리스트 생성하여 값 리턴
    }

    protected abstract boolean matches(Book book, String keyword);

    protected final boolean containsIgnoreCase(String text, String keyword) {
        return text.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }
}
