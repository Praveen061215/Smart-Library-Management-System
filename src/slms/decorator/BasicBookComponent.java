package slms.decorator;

import slms.domain.Book;

public class BasicBookComponent implements BookComponent {

    private final Book book;

    public BasicBookComponent(Book book) {
        this.book = book;
    }

    @Override
    public String getDescription() {
        return book.getTitle() + " by " + book.getAuthor();
    }
}
