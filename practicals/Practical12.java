import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Practical12 {
    public static void main(String[] args) throws SQLException {
        try (Connection db = LabDb.open()) {
            LabDb.sampleStudents(db);
            int id = 3;
            String insert = "INSERT INTO student (id, name, course, marks) VALUES (?, ?, ?, ?)";
            try (PreparedStatement add = db.prepareStatement(insert)) {
                add.setInt(1, id);
                add.setString(2, "Sam D'Souza");
                add.setString(3, "CSE");
                add.setInt(4, 91);
                System.out.println("Inserted: " + add.executeUpdate());
            }
            try (PreparedStatement update = db.prepareStatement("UPDATE student SET marks = ? WHERE id = ?")) {
                update.setInt(1, 95);
                update.setInt(2, id);
                System.out.println("Updated: " + update.executeUpdate());
            }
            try (PreparedStatement find = db.prepareStatement("SELECT name, marks FROM student WHERE id = ?")) {
                find.setInt(1, id);
                try (ResultSet row = find.executeQuery()) {
                    if (!row.next()) throw new SQLException("Student not found.");
                    String result = row.getString("name") + " scored " + row.getInt("marks");
                    System.out.println(result);
                    LabDb.saveResult(db, 12, result);
                }
            }
        }
    }
}
