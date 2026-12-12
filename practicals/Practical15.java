import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class Practical15 {
    public static void main(String[] args) throws SQLException {
        try (Connection db = LabDb.open()) {
            LabDb.sampleStudents(db);
            DatabaseMetaData info = db.getMetaData();
            System.out.println("Database: " + info.getDatabaseProductName() + " " + info.getDatabaseProductVersion());
            System.out.println("Driver: " + info.getDriverName() + " " + info.getDriverVersion());

            int count;
            try (Statement sql = db.createStatement();
                 ResultSet rows = sql.executeQuery("SELECT * FROM student")) {
                ResultSetMetaData columns = rows.getMetaData();
                count = columns.getColumnCount();
                System.out.println("Columns: " + count);
                for (int i = 1; i <= count; i++) {
                    System.out.println(columns.getColumnName(i) + " - " + columns.getColumnTypeName(i));
                }
            }
            LabDb.saveResult(db, 15, info.getDatabaseProductName() + " student table columns: " + count);
        }
    }
}
