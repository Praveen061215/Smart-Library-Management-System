package slms.state;

import slms.domain.Book;

public interface BookState {
    void borrow(Book book);
    void giveBack(Book book);
    void reserve(Book book);
    String getName();
}
