import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Practical13 {
    private static void createTable(Connection db, boolean demo) throws SQLException {
        // The demo uses a temporary table so it cannot modify a saved class list.
        String type = demo ? "TEMPORARY " : "";
        try (Statement sql = db.createStatement()) {
            sql.executeUpdate("CREATE " + type + "TABLE IF NOT EXISTS p13_students ("
                    + "id INT PRIMARY KEY, name VARCHAR(60) NOT NULL, course VARCHAR(40) NOT NULL,"
                    + " marks INT NOT NULL CHECK (marks BETWEEN 0 AND 100))");
        }
    }

    static void add(Connection db, int id, String name, String course, int marks) throws SQLException {
        if (name.isBlank() || course.isBlank()) {
            throw new IllegalArgumentException("Name and course are required.");
        }
        try (PreparedStatement insert = db.prepareStatement(
                "INSERT INTO p13_students (id, name, course, marks) VALUES (?, ?, ?, ?)")) {
            insert.setInt(1, id);
            insert.setString(2, name);
            insert.setString(3, course);
            insert.setInt(4, marks);
            insert.executeUpdate();
            System.out.println("Student added.");
        }
    }

    static int show(Connection db, Integer id) throws SQLException {
        String query = "SELECT id, name, course, marks FROM p13_students "
                + (id == null ? "ORDER BY id" : "WHERE id = ?");
        int count = 0;
        try (PreparedStatement find = db.prepareStatement(query)) {
            if (id != null) find.setInt(1, id);
            try (ResultSet rows = find.executeQuery()) {
                while (rows.next()) {
                    System.out.printf("%d  %s  %s  %d%n", rows.getInt("id"), rows.getString("name"),
                            rows.getString("course"), rows.getInt("marks"));
                    count++;
                }
            }
        }
        if (count == 0) System.out.println("No students found.");
        return count;
    }

    static void update(Connection db, int id, int marks) throws SQLException {
        try (PreparedStatement edit = db.prepareStatement("UPDATE p13_students SET marks = ? WHERE id = ?")) {
            edit.setInt(1, marks);
            edit.setInt(2, id);
            System.out.println("Updated: " + edit.executeUpdate());
        }
    }

    static void delete(Connection db, int id) throws SQLException {
        try (PreparedStatement remove = db.prepareStatement("DELETE FROM p13_students WHERE id = ?")) {
            remove.setInt(1, id);
            System.out.println("Deleted: " + remove.executeUpdate());
        }
    }

    static int number(Scanner in, String prompt, int min, int max) {
        System.out.print(prompt);
        int value = Integer.parseInt(in.nextLine().trim());
        if (value < min || value > max) {
            throw new IllegalArgumentException("Use a number from " + min + " to " + max + ".");
        }
        return value;
    }

    static void menu(Connection db) throws SQLException {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("1 Add   2 Display   3 Search   4 Update   5 Delete   6 Exit");
            if (!in.hasNextLine()) return;
            try {
                int choice = number(in, "Choice: ", 1, 6);
                if (choice == 6) return;
                if (choice == 2) {
                    show(db, null);
                    continue;
                }
                int id = number(in, "Student ID: ", 1, Integer.MAX_VALUE);
                if (choice == 1) {
                    System.out.print("Name: ");
                    String name = in.nextLine().trim();
                    System.out.print("Course: ");
                    String course = in.nextLine().trim();
                    add(db, id, name, course, number(in, "Marks: ", 0, 100));
                } else if (choice == 3) {
                    show(db, id);
                } else if (choice == 4) {
                    update(db, id, number(in, "New marks: ", 0, 100));
                } else {
                    delete(db, id);
                }
            } catch (IllegalArgumentException | java.sql.SQLIntegrityConstraintViolationException e) {
                System.out.println("Check your input. " + e.getMessage());
            } catch (java.util.NoSuchElementException end) {
                return;
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        boolean demo = args.length > 0 && args[0].equals("--demo");
        try (Connection db = LabDb.open()) {
            createTable(db, demo);
            if (demo) {
                add(db, 1, "Meera", "CSE", 85);
                add(db, 2, "Kabir", "AI", 72);
                show(db, null);
                update(db, 1, 90);
                show(db, 1);
                delete(db, 2);
            } else {
                menu(db);
            }
            try (Statement sql = db.createStatement();
                 ResultSet result = sql.executeQuery("SELECT COUNT(*) FROM p13_students")) {
                result.next();
                String summary = (demo ? "Demo" : "Saved") + " students: " + result.getInt(1);
                System.out.println(summary);
                LabDb.saveResult(db, 13, summary);
            }
        }
    }
}
