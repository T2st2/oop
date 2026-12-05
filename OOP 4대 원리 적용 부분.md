# \<OOP 4대 원리 적용 부분>

대표적인 예시로 주요 코드 한 부분씩을 가져왔습니다!!

## 1. 은닉성

Book.java 에서

```java
private final String title;
private final long priceWon;
public String title() { return title; }
public long priceWon() { return priceWon; }
```

private를 사용해 책의 정가와 제목에 직접 접근하는 것을 방지하고, final을 사용하여 값을 임의로 바꾸지 않게 막았습니다.

## 2. 상속성

TitleSearch.java 에서

```java
public final class TitleSearch extends BookSearch {
    @Override
    protected boolean matches(Book book, String keyword) {
        return containsIgnoreCase(book.title(), keyword);
    }
}
```

자식 클래스 3개(TitleSearch, CategorySearch, PublisherSearch)가 BookSearch의 search()를 물려받도록 설계하였습니다.  
자식 클래스 모두 동일한 검색 기능을 사용하여 중복되는 코드를 줄일 수 있게끔 하였습니다.

## 3. 다형성

BookMenu.java 에서

```java
List<BookSearch> methods = List.of(new TitleSearch(), new CategorySearch(), new PublisherSearch());
BookSearch search = methods.get(choice - 1);
List<Book> matches = library.search(search, readText("검색어: "));
```

부모 타입(BookSearch) 하나로 세개의 검색 객체 (TitleSearch(), CategorySearch(), PublisherSearch())를 다루게 만들었습니다.  
같은 matches() 호출이 검색 메뉴에서 선택에 따라 다르게 동작하게 됩니다.

## 4. 추상성

BookSearch.java 에서

```java
public abstract class BookSearch {
    public final List<Book> search(List<Book> books, String keyword) {
        return books.stream().filter(book -> matches(book, keyword)).toList();
    }
    protected abstract boolean matches(Book book, String keyword);
}
```

공통적으로 목록에서 조건에 맞는 책을 고르는 동작을 한번 정의해두고, 그 뒤의 추후 판단 기준인 일치 조건은 하위 클래스에 맡길 수 있게 구성하였습니다.
