package slms.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import slms.domain.Book;
import slms.domain.BorrowRecord;
import slms.domain.MembershipType;
import slms.domain.User;
import slms.observer.NotificationService;
import slms.strategy.FacultyFineStrategy;
import slms.strategy.FineStrategy;
import slms.strategy.GuestFineStrategy;
import slms.strategy.StudentFineStrategy;

public class LibraryService {

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, User> users = new HashMap<>();
    private final List<BorrowRecord> borrowRecords = new ArrayList<>();
    private final Map<String, List<String>> reservations = new HashMap<>();
    private final NotificationService notificationService = new NotificationService();

    public void addBook(Book book) {
        books.put(book.getBookId(), book);
    }

    public void addUser(User user) {
        users.put(user.getUserId(), user);
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public Book getBookById(String bookId) {
        return books.get(bookId);
    }

    public String updateBook(String bookId, String title, String author, String category, String isbn) {
        Book existing = books.get(bookId);
        if (existing == null) {
            return "Book not found";
        }

        Book updated = new Book.Builder(bookId, title, author, category, isbn)
                .tags(existing.getTags())
                .reviews(existing.getReviews())
                .edition(existing.getEdition())
                .build();
        books.put(bookId, updated);
        return "Book updated successfully";
    }

    public String deleteBook(String bookId) {
        Book removed = books.remove(bookId);
        if (removed == null) {
            return "Book not found";
        }
        return "Book deleted successfully";
    }

    public List<Book> searchBooks(String keyword) {
        String lower = keyword == null ? "" : keyword.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (lower.isEmpty()
                    || (b.getBookId() != null && b.getBookId().toLowerCase().contains(lower))
                    || (b.getTitle() != null && b.getTitle().toLowerCase().contains(lower))
                    || (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(lower))
                    || (b.getCategory() != null && b.getCategory().toLowerCase().contains(lower))
                    || (b.getIsbn() != null && b.getIsbn().toLowerCase().contains(lower))) {
                result.add(b);
            }
        }
        return result;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public User getUserById(String userId) {
        return users.get(userId);
    }

    public String updateUser(String userId, String name, String email, String contactNumber, MembershipType membershipType) {
        User existing = users.get(userId);
        if (existing == null) {
            return "User not found";
        }

        User updated = new User(userId, name, email, contactNumber, membershipType);
        updated.getBorrowHistory().addAll(existing.getBorrowHistory());
        users.put(userId, updated);
        return "User updated successfully";
    }

    public String deleteUser(String userId) {
        User removed = users.remove(userId);
        if (removed == null) {
            return "User not found";
        }
        // Note: borrowRecords and reservations are kept for history; can be cleaned if needed.
        return "User deleted successfully";
    }

    public List<User> searchUsers(String keyword) {
        String lower = keyword == null ? "" : keyword.toLowerCase();
        List<User> result = new ArrayList<>();
        for (User u : users.values()) {
            if (lower.isEmpty()
                    || (u.getUserId() != null && u.getUserId().toLowerCase().contains(lower))
                    || (u.getName() != null && u.getName().toLowerCase().contains(lower))
                    || (u.getEmail() != null && u.getEmail().toLowerCase().contains(lower))
                    || (u.getContactNumber() != null && u.getContactNumber().toLowerCase().contains(lower))) {
                result.add(u);
            }
        }
        return result;
    }

    public String borrowBook(String userId, String bookId) {
        User user = users.get(userId);
        Book book = books.get(bookId);
        if (user == null || book == null) {
            return "User or Book not found";
        }
        if (!"AVAILABLE".equals(book.getAvailabilityStatus())) {
            return "Book is not available";
        }

        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(getBorrowDays(user.getMembershipType()));
        BorrowRecord record = new BorrowRecord(bookId, userId, borrowDate, dueDate);
        book.getHistory().add(record);
        user.getBorrowHistory().add(record);
        borrowRecords.add(record);

        book.getState().borrow(book);
        return "Borrowed successfully. Due date: " + dueDate;
    }

    public String returnBook(String userId, String bookId, LocalDate returnDate) {
        User user = users.get(userId);
        Book book = books.get(bookId);
        if (user == null || book == null) {
            return "User or Book not found";
        }

        BorrowRecord found = null;
        for (BorrowRecord r : borrowRecords) {
            if (r.getBookId().equals(bookId) && r.getUserId().equals(userId) && r.getReturnDate() == null) {
                found = r;
                break;
            }
        }
        if (found == null) {
            return "No active borrow record";
        }
        found.setReturnDate(returnDate);

        double fine = getFineStrategy(user.getMembershipType()).calculateFine(found.getDueDate(), returnDate);
        book.getState().giveBack(book);

        StringBuilder sb = new StringBuilder();
        sb.append("Returned successfully.");
        if (fine > 0) {
            sb.append(" Fine: LKR ").append(fine);
        }

        List<String> resList = reservations.get(bookId);
        if (resList != null && !resList.isEmpty()) {
            notificationService.notifyAllObservers("Book " + book.getTitle() + " is now available for reservations queue.");
        }
        return sb.toString();
    }

    public String reserveBook(String userId, String bookId) {
        User user = users.get(userId);
        Book book = books.get(bookId);
        if (user == null || book == null) {
            return "User or Book not found";
        }
        if ("AVAILABLE".equals(book.getAvailabilityStatus())) {
            return "Book is available, you can borrow directly";
        }
        List<String> list = reservations.computeIfAbsent(bookId, k -> new ArrayList<>());
        if (!list.contains(userId)) {
            list.add(userId);
        }
        book.getState().reserve(book);
        return "Reservation placed";
    }

    private int getBorrowDays(MembershipType type) {
        switch (type) {
            case STUDENT:
                return 14;
            case FACULTY:
                return 30;
            case GUEST:
                return 7;
            default:
                return 14;
        }
    }

    private FineStrategy getFineStrategy(MembershipType type) {
        switch (type) {
            case STUDENT:
                return new StudentFineStrategy();
            case FACULTY:
                return new FacultyFineStrategy();
            case GUEST:
                return new GuestFineStrategy();
            default:
                return new StudentFineStrategy();
        }
    }
}
