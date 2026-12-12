import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Practical11 {
    public static void main(String[] args) throws SQLException {
        try (Connection db = LabDb.open();
             Statement sql = db.createStatement()) {
            sql.executeUpdate("CREATE TEMPORARY TABLE student (id INT PRIMARY KEY, "
                    + "name VARCHAR(60), course VARCHAR(40), marks INT)");
            int id = 101;
            String name = "Sam D'Souza";
            String course = "CSE";
            int marks = 86;
            if (args.length == 0 || !args[0].equals("--demo")) {
                Scanner input = new Scanner(System.in);
                System.out.print("Student ID: ");
                id = Integer.parseInt(input.nextLine().trim());
                System.out.print("Name: ");
                name = input.nextLine().trim();
                System.out.print("Course: ");
                course = input.nextLine().trim();
                System.out.print("Marks: ");
                marks = Integer.parseInt(input.nextLine().trim());
            }
            if (id < 1 || name.isEmpty() || course.isEmpty() || marks < 0 || marks > 100) {
                throw new IllegalArgumentException("Use a positive ID, a name, a course and marks from 0 to 100.");
            }

            // Use parameters for typed input and a Statement for fixed SQL.
            try (PreparedStatement add = db.prepareStatement("INSERT INTO student VALUES (?, ?, ?, ?)")) {
                add.setInt(1, id);
                add.setString(2, name);
                add.setString(3, course);
                add.setInt(4, marks);
                System.out.println("Inserted: " + add.executeUpdate());
            }
            int changed = sql.executeUpdate("UPDATE student SET marks = marks + 1 WHERE marks < 100");
            System.out.println("Updated: " + changed);
            try (ResultSet rows = sql.executeQuery("SELECT * FROM student")) {
                while (rows.next()) {
                    marks = rows.getInt("marks");
                    System.out.println(rows.getInt("id") + " " + rows.getString("name") + " "
                            + rows.getString("course") + " " + marks);
                }
            }
            int removed = sql.executeUpdate("DELETE FROM student");
            System.out.println("Deleted: " + removed);
            LabDb.saveResult(db, 11, "Final marks: " + marks + ", demo rows deleted: " + removed);
        }
    }
}
