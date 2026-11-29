package library;

public final class CategorySearch extends BookSearch { // 상속
    @Override
    protected boolean matches(Book book, String keyword) {
        return book.category().equalsIgnoreCase(keyword);
    } // 완전일치를 위한 equalsIgnoreCase 사용 (카테고리를 완전히 입력해야 정상 검색이 됨)
}
