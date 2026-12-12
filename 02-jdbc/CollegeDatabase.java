import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CollegeDatabase {
    public static void main(String[] args) throws SQLException {
        String url = "jdbc:h2:mem:college";
        try (Connection db = DriverManager.getConnection(url);
             Statement sql = db.createStatement()) {
            DatabaseMetaData info = db.getMetaData();
            System.out.println("Connected to " + info.getDatabaseProductName());
            System.out.println("Driver: " + info.getDriverName());
            System.out.println("URL: " + info.getURL());

            sql.executeUpdate("CREATE TABLE course (id INT PRIMARY KEY, title VARCHAR(40))");
            sql.executeUpdate("CREATE TABLE student (roll_no INT PRIMARY KEY, name VARCHAR(40), "
                    + "course_id INT REFERENCES course(id))");
            sql.executeUpdate("INSERT INTO course VALUES (1, 'Java'), (2, 'DBMS')");
            sql.executeUpdate("INSERT INTO student VALUES (101, 'Meera', 2), (102, 'Kabir', 1)");

            String query = "SELECT s.roll_no, s.name, c.title FROM student s "
                    + "JOIN course c ON s.course_id = c.id ORDER BY s.roll_no";
            try (ResultSet rows = sql.executeQuery(query)) {
                while (rows.next()) {
                    System.out.println(rows.getInt("roll_no") + "  " + rows.getString("name")
                            + "  " + rows.getString("title"));
                }
            }
        }
    }
}
