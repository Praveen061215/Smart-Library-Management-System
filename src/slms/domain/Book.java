package slms.domain;

import java.util.ArrayList;
import java.util.List;

import slms.state.AvailableState;
import slms.state.BookState;

public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private final String category;
    private final String isbn;
    private BookState state;
    private final List<BorrowRecord> history = new ArrayList<>();
    private final List<String> tags;
    private final List<String> reviews;
    private final String edition;

    private Book(Builder builder) {
        this.bookId = builder.bookId;
        this.title = builder.title;
        this.author = builder.author;
        this.category = builder.category;
        this.isbn = builder.isbn;
        this.state = new AvailableState();
        this.tags = builder.tags;
        this.reviews = builder.reviews;
        this.edition = builder.edition;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAvailabilityStatus() {
        return state.getName();
    }

    public void setState(BookState state) {
        this.state = state;
    }

    public BookState getState() {
        return state;
    }

    public List<BorrowRecord> getHistory() {
        return history;
    }

    public List<String> getTags() {
        return tags;
    }

    public List<String> getReviews() {
        return reviews;
    }

    public String getEdition() {
        return edition;
    }

    public static class Builder {
        private final String bookId;
        private final String title;
        private final String author;
        private final String category;
        private final String isbn;
        private List<String> tags = new ArrayList<>();
        private List<String> reviews = new ArrayList<>();
        private String edition = "";

        public Builder(String bookId, String title, String author, String category, String isbn) {
            this.bookId = bookId;
            this.title = title;
            this.author = author;
            this.category = category;
            this.isbn = isbn;
        }

        public Builder tags(List<String> tags) {
            this.tags = tags;
            return this;
        }

        public Builder reviews(List<String> reviews) {
            this.reviews = reviews;
            return this;
        }

        public Builder edition(String edition) {
            this.edition = edition;
            return this;
        }

        public Book build() {
            return new Book(this);
        }
    }
}
