import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public final class LabDb {
    private LabDb() {}

    private static String password() throws SQLException {
        String value = System.getenv("MYSQL_PASSWORD");
        if (value != null) return value;

        Console console = System.console();
        if (console == null) {
            throw new SQLException("Use a terminal for the password prompt or set MYSQL_PASSWORD.");
        }
        char[] input = console.readPassword("MySQL password: ");
        if (input == null) throw new SQLException("Password prompt cancelled.");
        try {
            return new String(input);
        } finally {
            Arrays.fill(input, ' ');
        }
    }

    public static Connection open() throws SQLException {
        String url = System.getenv("JAVA_PRACTICALS_URL");
        if (url == null || url.isBlank()) {
            url = "jdbc:mysql://localhost:3306/java_practicals?createDatabaseIfNotExist=true";
        }
        if (!url.startsWith("jdbc:mysql:")) {
            throw new SQLException("JAVA_PRACTICALS_URL must be a MySQL JDBC URL.");
        }
        String user = System.getenv("MYSQL_USER");
        if (user == null || user.isBlank()) user = "root";
        return DriverManager.getConnection(url, user, password());
    }

    // A temporary table lets each exercise start with its own student records.
    public static void sampleStudents(Connection db) throws SQLException {
        try (Statement st = db.createStatement()) {
            st.executeUpdate("CREATE TEMPORARY TABLE student (id INT PRIMARY KEY, "
                    + "name VARCHAR(60) NOT NULL, course VARCHAR(40) NOT NULL, "
                    + "marks INT NOT NULL CHECK (marks BETWEEN 0 AND 100))");
            st.executeUpdate("INSERT INTO student VALUES "
                    + "(1, 'Meera', 'CSE', 85), (2, 'Kabir', 'AI', 72)");
        }
    }

    public static void saveResult(int practical, String summary) throws SQLException {
        try (Connection db = open()) {
            saveResult(db, practical, summary);
        }
    }

    public static void saveResult(Connection db, int practical, String summary) throws SQLException {
        try (Statement st = db.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS practical_results ("
                    + "run_id BIGINT AUTO_INCREMENT PRIMARY KEY, practical_no INT NOT NULL, "
                    + "summary TEXT NOT NULL, run_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
        try (PreparedStatement log = db.prepareStatement(
                "INSERT INTO practical_results (practical_no, summary) VALUES (?, ?)")) {
            log.setInt(1, practical);
            log.setString(2, summary);
            log.executeUpdate();
        }
        System.out.println("Saved practical " + practical + " in MySQL.");
    }
}
