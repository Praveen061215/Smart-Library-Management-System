package slms.state;

import slms.domain.Book;

public class ReservedState implements BookState {
    @Override
    public void borrow(Book book) {
        book.setState(new BorrowedState());
    }

    @Override
    public void giveBack(Book book) {
        book.setState(new AvailableState());
    }

    @Override
    public void reserve(Book book) {
        // already reserved
    }

    @Override
    public String getName() {
        return "RESERVED";
    }
}
