package slms.state;

import slms.domain.Book;

public class BorrowedState implements BookState {
    @Override
    public void borrow(Book book) {
        // cannot borrow again
    }

    @Override
    public void giveBack(Book book) {
        book.setState(new AvailableState());
    }

    @Override
    public void reserve(Book book) {
        // cannot reserve while borrowed directly
    }

    @Override
    public String getName() {
        return "BORROWED";
    }
}
