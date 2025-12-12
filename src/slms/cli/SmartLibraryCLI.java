package slms.cli;

import java.time.LocalDate;
import java.util.Scanner;

import slms.domain.Book;
import slms.domain.MembershipType;
import slms.domain.User;
import slms.service.LibraryService;

public class SmartLibraryCLI {

    private final LibraryService service = new LibraryService();
    private final Scanner scanner = new Scanner(System.in);

    private static final String COLOR_RESET = "\u001B[0m";
    private static final String COLOR_GREEN = "\u001B[32m";
    private static final String COLOR_YELLOW = "\u001B[33m";
    private static final String COLOR_RED = "\u001B[31m";

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("        SMART LIBRARY MANAGEMENT SYSTEM        ");
            System.out.println("==============================================");
            System.out.println();
            System.out.println(" 1) 👤 Add User");
            System.out.println(" 2) 📚 Add Book");
            System.out.println(" 3) 📖 List Books");
            System.out.println(" 4) 👥 List Users");
            System.out.println(" 5) 📕 Borrow Book");
            System.out.println(" 6) 📗 Return Book");
            System.out.println(" 7) 📘 Reserve Book");
            System.out.println(" 8) 🛠️  User Management");
            System.out.println(" 9) 📚 Book Management");
            System.out.println(" 0) ❌ Exit");
            System.out.println("----------------------------------------------");

            int option;
            try {
                System.out.print("Select option (0-9): ");
                option = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                printError("Please enter a valid number between 0 and 9.");
                continue;
            }
            switch (option) {
                case 1:
                    addUser();
                    break;
                case 2:
                    addBook();
                    break;
                case 3:
                    listBooks();
                    break;
                case 4:
                    listUsers();
                    break;
                case 5:
                    borrowBook();
                    break;
                case 6:
                    returnBook();
                    break;
                case 7:
                    reserveBook();
                    break;
                case 8:
                    userManagementMenu();
                    break;
                case 9:
                    bookManagementMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    printWarning("Invalid option. Please select between 0 and 9.");
            }
        }
        printSuccess("Goodbye.");
    }

    private void addUser() {
        String id = "U" + (service.getAllUsers().size() + 1);
        String name;
        while (true) {
            System.out.print("Name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                printError("Name cannot be empty.");
            } else {
                break;
            }
        }

        String email;
        while (true) {
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            if (email.isEmpty() || !email.contains("@")) {
                printError("Please enter a valid email address.");
            } else {
                break;
            }
        }

        String contact;
        while (true) {
            System.out.print("Contact Number: ");
            contact = scanner.nextLine().trim();
            if (contact.isEmpty() || contact.length() < 7) {
                printError("Please enter a valid contact number (at least 7 digits).");
            } else {
                break;
            }
        }
        MembershipType type = null;
        while (type == null) {
            System.out.println("Membership Type:");
            System.out.println("1. Student");
            System.out.println("2. Faculty");
            System.out.println("3. Guest");
            System.out.print("Select option (1-3): ");
            String input = scanner.nextLine();
            int membershipChoice;
            try {
                membershipChoice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a number between 1 and 3.");
                continue;
            }

            switch (membershipChoice) {
                case 1:
                    type = MembershipType.STUDENT;
                    break;
                case 2:
                    type = MembershipType.FACULTY;
                    break;
                case 3:
                    type = MembershipType.GUEST;
                    break;
                default:
                    printWarning("Invalid choice. Please select 1, 2, or 3.");
            }
        }
        User user = new User(id, name, email, contact, type);
        service.addUser(user);
        printSuccess("User added successfully.");
        System.out.println("----------------------------------------------");
        System.out.println(" 👤 User ID   : " + id);
        System.out.println(" 👤 Name      : " + name);
        System.out.println(" 📧 Email     : " + email);
        System.out.println(" 📞 Contact   : " + contact);
        System.out.println(" 🎫 Membership: " + type);
        System.out.println("----------------------------------------------\n");
    }

    private String selectBookCategory() {
        while (true) {
            System.out.println("Category:");
            System.out.println("1. Fiction");
            System.out.println("2. Non-fiction");
            System.out.println("3. Science");
            System.out.println("4. History");
            System.out.println("5. Technology");
            System.out.println("6. Other (type manually)");
            System.out.print("Select option (1-6): ");
            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a number between 1 and 6.");
                continue;
            }
            switch (choice) {
                case 1:
                    return "Fiction";
                case 2:
                    return "Non-fiction";
                case 3:
                    return "Science";
                case 4:
                    return "History";
                case 5:
                    return "Technology";
                case 6:
                    System.out.print("Enter custom category: ");
                    String custom = scanner.nextLine().trim();
                    if (custom.isEmpty()) {
                        printWarning("Category left empty. Using '(none)'.");
                        return "(none)";
                    }
                    return custom;
                default:
                    printWarning("Invalid choice. Please select between 1 and 6.");
            }
        }
    }

    private void addBook() {
        String id = "B" + (service.getAllBooks().size() + 1);
        String title;
        while (true) {
            System.out.print("Title: ");
            title = scanner.nextLine().trim();
            if (title.isEmpty()) {
                printError("Title cannot be empty.");
            } else {
                break;
            }
        }

        String author;
        while (true) {
            System.out.print("Author: ");
            author = scanner.nextLine().trim();
            if (author.isEmpty()) {
                printError("Author cannot be empty.");
            } else {
                break;
            }
        }

        String category = selectBookCategory();
        String isbn = "ISBN" + String.format("%05d", service.getAllBooks().size() + 1);
        Book.Builder builder = new Book.Builder(id, title, author, category, isbn);
        Book book = builder.build();
        service.addBook(book);
        printSuccess("Book added successfully.");
        System.out.println("----------------------------------------------");
        System.out.println(" 📚 Book ID : " + id);
        System.out.println(" 📖 Title   : " + title);
        System.out.println(" ✍️  Author  : " + author);
        System.out.println(" 🏷️  Category: " + (category.isEmpty() ? "(none)" : category));
        System.out.println(" 🔢 ISBN    : " + isbn);
        System.out.println("----------------------------------------------\n");
    }

    private void listBooks() {
        var books = service.getAllBooks();
        if (books.isEmpty()) {
            printWarning("No books in the system yet.");
            System.out.println();
            return;
        }
        System.out.println("----------------------------------------------");
        System.out.println(" Books (" + books.size() + "):");
        for (Book b : books) {
            System.out.println(" 📚 " + b.getBookId() + " - " + b.getTitle() + " | " + b.getAuthor() + " [" + b.getAvailabilityStatus() + "]");
        }
        System.out.println("----------------------------------------------\n");
    }

    private void listUsers() {
        for (User u : service.getAllUsers()) {
            System.out.println(u.getUserId() + " - " + u.getName() + " (" + u.getMembershipType() + ")");
        }
        System.out.println();
    }

    private void userManagementMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("              🛠️  USER MANAGEMENT              ");
            System.out.println("==============================================");
            System.out.println(" 1) ✏️  Update User Details");
            System.out.println(" 2) 🗑️  Delete User");
            System.out.println(" 3) 🔍 Search User");
            System.out.println(" 0) ⬅️  Back to Main Menu");
            System.out.println("----------------------------------------------");

            int option;
            try {
                System.out.print("Select option (0-3): ");
                option = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                printError("Please enter a valid number between 0 and 3.");
                continue;
            }

            switch (option) {
                case 1:
                    updateUserDetails();
                    break;
                case 2:
                    deleteUser();
                    break;
                case 3:
                    searchUsers();
                    break;
                case 0:
                    inMenu = false;
                    break;
                default:
                    printWarning("Invalid option. Please select between 0 and 3.");
            }
        }
    }

    private void updateUserDetails() {
        while (true) {
            System.out.print("Enter User ID to update (or 0 to cancel): ");
            String userId = scanner.nextLine().trim();
            if ("0".equals(userId)) {
                printWarning("Update cancelled.");
                return;
            }
            User existing = service.getUserById(userId);
            if (existing == null) {
                printError("User not found. Please check the ID and try again.");
                continue;
            }

            System.out.println("----------------------------------------------");
            System.out.println(" Current details:");
            System.out.println(" 👤 User ID   : " + existing.getUserId());
            System.out.println(" 👤 Name      : " + existing.getName());
            System.out.println(" 📧 Email     : " + existing.getEmail());
            System.out.println(" 📞 Contact   : " + existing.getContactNumber());
            System.out.println(" 🎫 Membership: " + existing.getMembershipType());
            System.out.println("----------------------------------------------");

            String name;
            while (true) {
                System.out.print("New Name (leave empty to keep '" + existing.getName() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    name = existing.getName();
                    break;
                }
                name = input;
                if (name.isEmpty()) {
                    printError("Name cannot be empty.");
                } else {
                    break;
                }
            }

            String email;
            while (true) {
                System.out.print("New Email (leave empty to keep '" + existing.getEmail() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    email = existing.getEmail();
                    break;
                }
                email = input;
                if (email.isEmpty() || !email.contains("@")) {
                    printError("Please enter a valid email address.");
                } else {
                    break;
                }
            }

            String contact;
            while (true) {
                System.out.print("New Contact (leave empty to keep '" + existing.getContactNumber() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    contact = existing.getContactNumber();
                    break;
                }
                contact = input;
                if (contact.isEmpty() || contact.length() < 7) {
                    printError("Please enter a valid contact number (at least 7 digits).");
                } else {
                    break;
                }
            }

            MembershipType membershipType = existing.getMembershipType();
            while (true) {
                System.out.println("Membership Type (leave empty to keep '" + membershipType + "'):");
                System.out.println("1. Student");
                System.out.println("2. Faculty");
                System.out.println("3. Guest");
                System.out.print("Select option (1-3 or Enter to keep): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    break;
                }
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    printError("Please enter a number between 1 and 3 or press Enter to keep.");
                    continue;
                }
                switch (choice) {
                    case 1:
                        membershipType = MembershipType.STUDENT;
                        break;
                    case 2:
                        membershipType = MembershipType.FACULTY;
                        break;
                    case 3:
                        membershipType = MembershipType.GUEST;
                        break;
                    default:
                        printWarning("Invalid choice. Please select 1, 2, or 3.");
                        continue;
                }
                break;
            }

            String result = service.updateUser(userId, name, email, contact, membershipType);
            if ("User updated successfully".equals(result)) {
                printSuccess(result);
                System.out.println("----------------------------------------------");
                System.out.println(" 👤 User ID   : " + userId);
                System.out.println(" 👤 Name      : " + name);
                System.out.println(" 📧 Email     : " + email);
                System.out.println(" 📞 Contact   : " + contact);
                System.out.println(" 🎫 Membership: " + membershipType);
                System.out.println("----------------------------------------------\n");
                return;
            } else {
                printError(result);
            }
        }
    }

    private void deleteUser() {
        while (true) {
            System.out.print("Enter User ID to delete (or 0 to cancel): ");
            String userId = scanner.nextLine().trim();
            if ("0".equals(userId)) {
                printWarning("Delete cancelled.");
                return;
            }
            User existing = service.getUserById(userId);
            if (existing == null) {
                printError("User not found. Please check the ID and try again.");
                continue;
            }

            System.out.println("----------------------------------------------");
            System.out.println(" About to delete user:");
            System.out.println(" 👤 User ID   : " + existing.getUserId());
            System.out.println(" 👤 Name      : " + existing.getName());
            System.out.println(" 📧 Email     : " + existing.getEmail());
            System.out.println(" 📞 Contact   : " + existing.getContactNumber());
            System.out.println(" 🎫 Membership: " + existing.getMembershipType());
            System.out.println("----------------------------------------------");
            System.out.print("Are you sure you want to delete this user? (Y/N): ");
            String confirm = scanner.nextLine().trim().toUpperCase();
            if (!"Y".equals(confirm)) {
                printWarning("Delete cancelled.");
                return;
            }

            String result = service.deleteUser(userId);
            if ("User deleted successfully".equals(result)) {
                printSuccess(result);
                System.out.println();
                return;
            } else {
                printError(result);
            }
        }
    }

    private void searchUsers() {
        System.out.print("Enter search text (name/email/contact, leave empty for all users): ");
        String keyword = scanner.nextLine().trim();
        var users = service.searchUsers(keyword);
        if (users.isEmpty()) {
            printWarning("No users found matching the search criteria.");
            System.out.println();
            return;
        }
        System.out.println("----------------------------------------------");
        System.out.println(" Search results (" + users.size() + " users):");
        for (User u : users) {
            System.out.println(" 👤 " + u.getUserId() + " - " + u.getName() + " | " + u.getEmail() + " | " + u.getContactNumber() + " (" + u.getMembershipType() + ")");
        }
        System.out.println("----------------------------------------------\n");
    }

    private void bookManagementMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("              📚 BOOK MANAGEMENT              ");
            System.out.println("==============================================");
            System.out.println(" 1) ✏️  Update Book Details");
            System.out.println(" 2) 🗑️  Delete Book");
            System.out.println(" 3) 🔍 Search Book");
            System.out.println(" 0) ⬅️  Back to Main Menu");
            System.out.println("----------------------------------------------");

            int option;
            try {
                System.out.print("Select option (0-3): ");
                option = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                printError("Please enter a valid number between 0 and 3.");
                continue;
            }

            switch (option) {
                case 1:
                    updateBookDetails();
                    break;
                case 2:
                    deleteBook();
                    break;
                case 3:
                    searchBooks();
                    break;
                case 0:
                    inMenu = false;
                    break;
                default:
                    printWarning("Invalid option. Please select between 0 and 3.");
            }
        }
    }

    private void updateBookDetails() {
        while (true) {
            System.out.print("Enter Book ID to update (or 0 to cancel): ");
            String bookId = scanner.nextLine().trim();
            if ("0".equals(bookId)) {
                printWarning("Update cancelled.");
                return;
            }
            Book existing = service.getBookById(bookId);
            if (existing == null) {
                printError("Book not found. Please check the ID and try again.");
                continue;
            }

            System.out.println("----------------------------------------------");
            System.out.println(" Current details:");
            System.out.println(" 📚 Book ID : " + existing.getBookId());
            System.out.println(" 📖 Title   : " + existing.getTitle());
            System.out.println(" ✍️  Author  : " + existing.getAuthor());
            System.out.println(" 🏷️  Category: " + existing.getCategory());
            System.out.println(" 🔢 ISBN    : " + existing.getIsbn());
            System.out.println("----------------------------------------------");

            String title;
            while (true) {
                System.out.print("New Title (leave empty to keep '" + existing.getTitle() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    title = existing.getTitle();
                    break;
                }
                title = input;
                if (title.isEmpty()) {
                    printError("Title cannot be empty.");
                } else {
                    break;
                }
            }

            String author;
            while (true) {
                System.out.print("New Author (leave empty to keep '" + existing.getAuthor() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    author = existing.getAuthor();
                    break;
                }
                author = input;
                if (author.isEmpty()) {
                    printError("Author cannot be empty.");
                } else {
                    break;
                }
            }

            String category = existing.getCategory();
            while (true) {
                System.out.println("Category (leave empty to keep '" + category + "'):");
                System.out.println("1. Fiction");
                System.out.println("2. Non-fiction");
                System.out.println("3. Science");
                System.out.println("4. History");
                System.out.println("5. Technology");
                System.out.println("6. Other (type manually)");
                System.out.print("Select option (1-6 or Enter to keep): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    break;
                }
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    printError("Please enter a number between 1 and 6 or press Enter to keep.");
                    continue;
                }
                switch (choice) {
                    case 1:
                        category = "Fiction";
                        break;
                    case 2:
                        category = "Non-fiction";
                        break;
                    case 3:
                        category = "Science";
                        break;
                    case 4:
                        category = "History";
                        break;
                    case 5:
                        category = "Technology";
                        break;
                    case 6:
                        System.out.print("Enter custom category: ");
                        String custom = scanner.nextLine().trim();
                        if (custom.isEmpty()) {
                            printWarning("Category left empty. Keeping previous value.");
                        } else {
                            category = custom;
                        }
                        break;
                    default:
                        printWarning("Invalid choice. Please select between 1 and 6.");
                        continue;
                }
                break;
            }

            String isbn;
            while (true) {
                System.out.print("New ISBN (leave empty to keep '" + existing.getIsbn() + "'): ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    isbn = existing.getIsbn();
                    break;
                }
                isbn = input;
                if (isbn.isEmpty()) {
                    printError("ISBN cannot be empty.");
                } else {
                    break;
                }
            }

            String result = service.updateBook(bookId, title, author, category, isbn);
            if ("Book updated successfully".equals(result)) {
                printSuccess(result);
                System.out.println("----------------------------------------------");
                System.out.println(" 📚 Book ID : " + bookId);
                System.out.println(" 📖 Title   : " + title);
                System.out.println(" ✍️  Author  : " + author);
                System.out.println(" 🏷️  Category: " + category);
                System.out.println(" 🔢 ISBN    : " + isbn);
                System.out.println("----------------------------------------------\n");
                return;
            } else {
                printError(result);
            }
        }
    }

    private void deleteBook() {
        while (true) {
            System.out.print("Enter Book ID to delete (or 0 to cancel): ");
            String bookId = scanner.nextLine().trim();
            if ("0".equals(bookId)) {
                printWarning("Delete cancelled.");
                return;
            }
            Book existing = service.getBookById(bookId);
            if (existing == null) {
                printError("Book not found. Please check the ID and try again.");
                continue;
            }

            System.out.println("----------------------------------------------");
            System.out.println(" About to delete book:");
            System.out.println(" 📚 Book ID : " + existing.getBookId());
            System.out.println(" 📖 Title   : " + existing.getTitle());
            System.out.println(" ✍️  Author  : " + existing.getAuthor());
            System.out.println(" 🏷️  Category: " + existing.getCategory());
            System.out.println(" 🔢 ISBN    : " + existing.getIsbn());
            System.out.println("----------------------------------------------");
            System.out.print("Are you sure you want to delete this book? (Y/N): ");
            String confirm = scanner.nextLine().trim().toUpperCase();
            if (!"Y".equals(confirm)) {
                printWarning("Delete cancelled.");
                return;
            }

            String result = service.deleteBook(bookId);
            if ("Book deleted successfully".equals(result)) {
                printSuccess(result);
                System.out.println();
                return;
            } else {
                printError(result);
            }
        }
    }

    private void searchBooks() {
        System.out.print("Enter search text (ID/title/author/category/ISBN, leave empty for all books): ");
        String keyword = scanner.nextLine().trim();
        var books = service.searchBooks(keyword);
        if (books.isEmpty()) {
            printWarning("No books found matching the search criteria.");
            System.out.println();
            return;
        }
        System.out.println("----------------------------------------------");
        System.out.println(" Search results (" + books.size() + " books):");
        for (Book b : books) {
            System.out.println(" 📚 " + b.getBookId() + " - " + b.getTitle() + " | " + b.getAuthor() + " | " + b.getCategory() + " | " + b.getIsbn() + " [" + b.getAvailabilityStatus() + "]");
        }
        System.out.println("----------------------------------------------\n");
    }

    private void borrowBook() {
        while (true) {
            System.out.print("User ID: ");
            String userId = scanner.nextLine().trim();
            System.out.print("Book ID: ");
            String bookId = scanner.nextLine().trim();

            String result = service.borrowBook(userId, bookId);
            boolean ok = handleServiceResult(result);
            System.out.println();
            if (ok) {
                break; // go back to main menu on success
            } else {
                printWarning("Please try again with correct User ID and Book ID.\n");
            }
        }
    }

    private void returnBook() {
        while (true) {
            System.out.print("User ID: ");
            String userId = scanner.nextLine().trim();
            System.out.print("Book ID: ");
            String bookId = scanner.nextLine().trim();
            LocalDate returnDate = LocalDate.now();
            String result = service.returnBook(userId, bookId, returnDate);
            boolean ok = handleServiceResult(result);
            System.out.println();
            if (ok) {
                break;
            } else {
                printWarning("Please check the IDs or active borrow record and try again.\n");
            }
        }
    }

    private void reserveBook() {
        while (true) {
            System.out.print("User ID: ");
            String userId = scanner.nextLine().trim();
            System.out.print("Book ID: ");
            String bookId = scanner.nextLine().trim();
            String result = service.reserveBook(userId, bookId);
            boolean ok = handleServiceResult(result);
            System.out.println();
            if (ok) {
                break;
            } else {
                printWarning("Please check the IDs or book availability and try again.\n");
            }
        }
    }

    private boolean handleServiceResult(String result) {
        if (result == null) {
            printError("Unknown error.");
            return false;
        }
        if (result.startsWith("Borrowed") || result.startsWith("Returned") || result.startsWith("Reservation")) {
            printSuccess(result);
            return true;
        } else if (result.startsWith("Book is available")) {
            printWarning(result);
            return false;
        } else {
            printError(result);
            return false;
        }
    }

    private void printSuccess(String message) {
        System.out.println(COLOR_GREEN + "✅ " + message + COLOR_RESET);
    }

    private void printWarning(String message) {
        System.out.println(COLOR_YELLOW + "⚠️  " + message + COLOR_RESET);
    }

    private void printError(String message) {
        System.out.println(COLOR_RED + "❌ " + message + COLOR_RESET);
    }
}
