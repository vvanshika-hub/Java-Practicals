import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LibraryBooks {
    static class Book {
        final int id;
        final String title;
        final int copies;

        Book(int id, String title, int copies) {
            this.id = id;
            this.title = title;
            this.copies = copies;
        }

        @Override
        public String toString() {
            return id + "  " + title + "  (" + copies + " copies)";
        }
    }

    static void add(Connection db, Book book) throws SQLException {
        try (PreparedStatement insert = db.prepareStatement(
                "INSERT INTO book (id, title, copies) VALUES (?, ?, ?)")) {
            insert.setInt(1, book.id);
            insert.setString(2, book.title);
            insert.setInt(3, book.copies);
            insert.executeUpdate();
        }
    }

    static void showBooks(Connection db) throws SQLException {
        try (Statement query = db.createStatement();
             ResultSet rows = query.executeQuery("SELECT id, title, copies FROM book ORDER BY id")) {
            while (rows.next()) {
                Book book = new Book(rows.getInt("id"), rows.getString("title"), rows.getInt("copies"));
                System.out.println(book);
            }
        }
    }

    static int changeCopies(Connection db, int id, int copies) throws SQLException {
        try (PreparedStatement update = db.prepareStatement("UPDATE book SET copies = ? WHERE id = ?")) {
            update.setInt(1, copies);
            update.setInt(2, id);
            return update.executeUpdate();
        }
    }

    static int remove(Connection db, int id) throws SQLException {
        try (PreparedStatement delete = db.prepareStatement("DELETE FROM book WHERE id = ?")) {
            delete.setInt(1, id);
            return delete.executeUpdate();
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection db = DriverManager.getConnection("jdbc:h2:mem:library")) {
            try (Statement sql = db.createStatement()) {
                sql.executeUpdate("CREATE TABLE book (id INT PRIMARY KEY, title VARCHAR(80) NOT NULL,"
                        + " copies INT NOT NULL CHECK (copies >= 0))");
            }
            add(db, new Book(11, "Malgudi Days", 4));
            add(db, new Book(12, "The Blue Umbrella", 3));
            System.out.println("Before changes:");
            showBooks(db);
            System.out.println("Rows updated: " + changeCopies(db, 11, 6));
            System.out.println("Rows deleted: " + remove(db, 12));
            System.out.println("After changes:");
            showBooks(db);
        }
    }
}
