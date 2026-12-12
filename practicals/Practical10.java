import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Practical10 {
    public static void main(String[] args) throws SQLException {
        try (Connection db = LabDb.open();
             Statement sql = db.createStatement()) {
            System.out.println("Connected to " + db.getMetaData().getDatabaseProductName());
            sql.executeUpdate("CREATE TEMPORARY TABLE student (id INT PRIMARY KEY, "
                    + "name VARCHAR(60), course_id INT, marks INT)");
            sql.executeUpdate("CREATE TEMPORARY TABLE course (id INT PRIMARY KEY, title VARCHAR(40))");
            sql.executeUpdate("INSERT INTO course VALUES (1, 'Java'), (2, 'DBMS')");
            int added = sql.executeUpdate("INSERT INTO student VALUES "
                    + "(101, 'Meera', 2, 85), (102, 'Kabir', 1, 72)");

            String query = "SELECT s.id, s.name, c.title, s.marks FROM student s "
                    + "JOIN course c ON s.course_id = c.id ORDER BY s.id";
            try (ResultSet rows = sql.executeQuery(query)) {
                while (rows.next()) {
                    System.out.printf("%d  %s  %s  %d%n", rows.getInt("id"), rows.getString("name"),
                            rows.getString("title"), rows.getInt("marks"));
                }
            }
            LabDb.saveResult(db, 10, "Students added and matched to courses: " + added);
        }
    }
}
