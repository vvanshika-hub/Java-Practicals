import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class Practical01 {
    static class Student {
        final int roll;
        final String name;
        int marks;

        Student(int roll, String name, int marks) {
            this.roll = roll;
            this.name = name;
            this.marks = marks;
        }

        @Override
        public String toString() {
            return roll + " " + name + " (" + marks + ")";
        }
    }

    public static void main(String[] args) throws Exception {
        ArrayList<Student> students = new ArrayList<>();
        HashMap<Integer, Student> byRoll = new HashMap<>();
        HashSet<Integer> ids = new HashSet<>();
        Student[] entries = {
            new Student(101, "Meera", 84), new Student(102, "Kabir", 72),
            new Student(103, "Tara", 80), new Student(102, "Kabir", 72)
        };

        for (Student student : entries) {
            if (!ids.add(student.roll)) {
                System.out.println("Duplicate roll skipped: " + student.roll);
                continue;
            }
            students.add(student);
            byRoll.put(student.roll, student);
        }
        System.out.println("Before changes: " + students);
        Student found = byRoll.get(102);
        System.out.println("Search for 102: " + found);
        found.marks = 95;

        Student removed = byRoll.remove(103);
        students.remove(removed);
        ids.remove(removed.roll);
        students.sort((a, b) -> Integer.compare(b.marks, a.marks));

        String summary = "By marks: " + students + " | Unique rolls: " + ids.size();
        System.out.println(summary);
        LabDb.saveResult(1, summary);
    }
}
