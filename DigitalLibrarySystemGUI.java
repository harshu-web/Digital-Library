import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class DigitalLibrarySystemGUI {

    static class Book {
        String title, author, genre;
        boolean isBorrowed = false;

        Book(String t, String a, String g) {
            title = t; author = a; genre = g;
        }

        public String toString() {
            return title + " | " + author + " | " + genre + (isBorrowed ? " (Borrowed)" : "");
        }
    }

    static class User {
        String username, password;
        java.util.List<Book> borrowedBooks = new ArrayList<>();
        User(String u, String p) { username = u; password = p; }
    }

    static Map<String, User> users = new HashMap<>();
    static java.util.List<Book> books = new ArrayList<>();
    static final String ADMIN_PASSWORD = "admin123";

    public static void main(String[] args) {
        seedBooks();
        showMainMenu();
    }

    static void showMainMenu() {
        JFrame frame = new JFrame("Digital Library System");
        frame.setSize(350, 300);
        frame.setLayout(new GridLayout(5, 1));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton adminBtn = new JButton("Admin Login");
        JButton userLoginBtn = new JButton("User Login");
        JButton signupBtn = new JButton("User Signup");
        JButton exitBtn = new JButton("Exit");

        adminBtn.addActionListener(e -> adminLogin());
        userLoginBtn.addActionListener(e -> userLogin());
        signupBtn.addActionListener(e -> userSignup());
        exitBtn.addActionListener(e -> System.exit(0));

        frame.add(new JLabel("Welcome to Digital Library System", SwingConstants.CENTER));
        frame.add(adminBtn);
        frame.add(userLoginBtn);
        frame.add(signupBtn);
        frame.add(exitBtn);
        frame.setVisible(true);
    }

    // ---------- ADMIN ----------
    static void adminLogin() {
        String pass = JOptionPane.showInputDialog("Enter Admin Password:");
        if (pass == null) return;
        if (!pass.equals(ADMIN_PASSWORD)) {
            JOptionPane.showMessageDialog(null, "Incorrect Password");
            return;
        }
        showAdminMenu();
    }

    static void showAdminMenu() {
        JFrame frame = new JFrame("Admin Menu");
        frame.setSize(350, 300);
        frame.setLayout(new GridLayout(6, 1));

        JButton viewBtn = new JButton("View All Books");
        JButton addBtn = new JButton("Add Book");
        JButton removeBtn = new JButton("Remove Book");
        JButton viewUsersBtn = new JButton("View Users");
        JButton logoutBtn = new JButton("Logout");

        viewBtn.addActionListener(e -> viewBooks());
        addBtn.addActionListener(e -> addBook());
        removeBtn.addActionListener(e -> removeBook());
        viewUsersBtn.addActionListener(e -> viewUsers());
        logoutBtn.addActionListener(e -> frame.dispose());

        frame.add(new JLabel("Admin Panel", SwingConstants.CENTER));
        frame.add(viewBtn);
        frame.add(addBtn);
        frame.add(removeBtn);
        frame.add(viewUsersBtn);
        frame.add(logoutBtn);
        frame.setVisible(true);
    }

    // ---------- USER ----------
    static void userSignup() {
        String uname = JOptionPane.showInputDialog("Enter Username:");
        if (uname == null || uname.isEmpty()) return;
        if (users.containsKey(uname)) {
            JOptionPane.showMessageDialog(null, "Username Already Exists!");
            return;
        }
        String pass = JOptionPane.showInputDialog("Enter Password:");
        users.put(uname, new User(uname, pass));
        JOptionPane.showMessageDialog(null, "Signup Successful!");
    }

    static void userLogin() {
        String uname = JOptionPane.showInputDialog("Username:");
        String pass = JOptionPane.showInputDialog("Password:");
        User user = users.get(uname);
        if (user == null || !user.password.equals(pass)) {
            JOptionPane.showMessageDialog(null, "Invalid Login!");
            return;
        }
        showUserMenu(user);
    }

    static void showUserMenu(User user) {
        JFrame frame = new JFrame("User Menu - " + user.username);
        frame.setSize(350, 300);
        frame.setLayout(new GridLayout(6, 1));

        JButton viewBtn = new JButton("View Books");
        JButton borrowBtn = new JButton("Borrow Book");
        JButton returnBtn = new JButton("Return Book");
        JButton borrowedBtn = new JButton("My Borrowed Books");
        JButton recBtn = new JButton("Get Recommendations");
        JButton logoutBtn = new JButton("Logout");

        viewBtn.addActionListener(e -> viewBooks());
        borrowBtn.addActionListener(e -> borrowBook(user));
        returnBtn.addActionListener(e -> returnBook(user));
        borrowedBtn.addActionListener(e -> viewBorrowedBooks(user));
        recBtn.addActionListener(e -> recommendBooks(user));
        logoutBtn.addActionListener(e -> frame.dispose());

        frame.add(new JLabel("Welcome, " + user.username, SwingConstants.CENTER));
        frame.add(viewBtn);
        frame.add(borrowBtn);
        frame.add(returnBtn);
        frame.add(borrowedBtn);
        frame.add(recBtn);
        frame.add(logoutBtn);

        frame.setVisible(true);
    }

    // ---------- FUNCTIONS ----------
    static void seedBooks() {
        books.add(new Book("The Hobbit", "Tolkien", "Fantasy"));
        books.add(new Book("1984", "George Orwell", "Dystopian"));
        books.add(new Book("Harry Potter", "J.K. Rowling", "Fantasy"));
    }

    static void viewBooks() {
        JOptionPane.showMessageDialog(null, listToString(books), "Books", JOptionPane.PLAIN_MESSAGE);
    }

    static void addBook() {
        String t = JOptionPane.showInputDialog("Title:");
        String a = JOptionPane.showInputDialog("Author:");
        String g = JOptionPane.showInputDialog("Genre:");
        books.add(new Book(t, a, g));
        JOptionPane.showMessageDialog(null, "Book Added!");
    }

    static void removeBook() {
        String list = listToString(books);
        String indexStr = JOptionPane.showInputDialog("Books:\n" + list + "\nEnter book number to remove:");
        int index = Integer.parseInt(indexStr) - 1;
        if (index >= 0 && index < books.size())
            JOptionPane.showMessageDialog(null, "Removed: " + books.remove(index).title);
    }

    static void viewUsers() {
        JOptionPane.showMessageDialog(null, String.join("\n", users.keySet()), "Users", JOptionPane.PLAIN_MESSAGE);
    }

    static void borrowBook(User user) {
        String list = listToString(books);
        String indexStr = JOptionPane.showInputDialog("Books:\n" + list + "\nEnter book number:");
        int index = Integer.parseInt(indexStr) - 1;

        Book b = books.get(index);
        if (b.isBorrowed) {
            JOptionPane.showMessageDialog(null, "Already Borrowed!");
        } else {
            b.isBorrowed = true;
            user.borrowedBooks.add(b);
            JOptionPane.showMessageDialog(null, "You Borrowed: " + b.title);
        }
    }

    static void returnBook(User user) {
        String list = listToString(user.borrowedBooks);
        String indexStr = JOptionPane.showInputDialog("Your Books:\n" + list + "\nEnter book number:");
        int index = Integer.parseInt(indexStr) - 1;

        Book b = user.borrowedBooks.remove(index);
        b.isBorrowed = false;
        JOptionPane.showMessageDialog(null, "Returned: " + b.title);
    }

    static void viewBorrowedBooks(User user) {
        JOptionPane.showMessageDialog(null, listToString(user.borrowedBooks), "Borrowed Books", JOptionPane.PLAIN_MESSAGE);
    }

    static void recommendBooks(User user) {
        if (user.borrowedBooks.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Borrow books first!");
            return;
        }

        Map<String, Integer> genreCount = new HashMap<>();
        for (Book b : user.borrowedBooks)
            genreCount.put(b.genre, genreCount.getOrDefault(b.genre, 0) + 1);

        String favGenre = Collections.max(genreCount.entrySet(), Map.Entry.comparingByValue()).getKey();
        StringBuilder sb = new StringBuilder("Recommended (" + favGenre + "):\n");
        for (Book b : books)
            if (b.genre.equalsIgnoreCase(favGenre) && !user.borrowedBooks.contains(b))
                sb.append(b).append("\n");

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    static String listToString(java.util.List<Book> list) {
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (Book b : list) sb.append(i++).append(". ").append(b).append("\n");
        return sb.toString();
    }
}