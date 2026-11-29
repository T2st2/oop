package library;

public final class PublisherSearch extends BookSearch { // 상속
    @Override
    protected boolean matches(Book book, String keyword) {
        return containsIgnoreCase(book.publisher(), keyword);
    } // 부분일치를 위한 containsIgnoreCase 사용 (출판사 이름의 일부를 쳐도 정상 검색이 됨)
}
