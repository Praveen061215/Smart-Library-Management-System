package slms.state;

import slms.domain.Book;

public class AvailableState implements BookState {
    @Override
    public void borrow(Book book) {
        book.setState(new BorrowedState());
    }

    @Override
    public void giveBack(Book book) {
        // already available
    }

    @Override
    public void reserve(Book book) {
        book.setState(new ReservedState());
    }

    @Override
    public String getName() {
        return "AVAILABLE";
    }
}
