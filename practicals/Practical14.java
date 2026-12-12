import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Practical14 {
    static class Student {
        final int id;
        final String name;
        final int marks;

        Student(int id, String name, int marks) {
            this.id = id;
            this.name = name;
            this.marks = marks;
        }

        @Override
        public String toString() {
            return id + "  " + name + "  " + marks;
        }
    }

    public static void main(String[] args) throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection db = LabDb.open()) {
            LabDb.sampleStudents(db);
            try (Statement sql = db.createStatement();
                 ResultSet rows = sql.executeQuery("SELECT id, name, marks FROM student ORDER BY id")) {
                while (rows.next()) {
                    students.add(new Student(rows.getInt("id"), rows.getString("name"), rows.getInt("marks")));
                }
            }
            students.forEach(System.out::println);
            LabDb.saveResult(db, 14, "Student objects in the list: " + students.size());
        }
    }
}
