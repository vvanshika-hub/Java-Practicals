import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Practical19 {
    static class Student {
        final String name;
        final String department;
        final int marks;

        Student(String name, String department, int marks) {
            this.name = name;
            this.department = department;
            this.marks = marks;
        }

        @Override
        public String toString() {
            return name + " (" + marks + ")";
        }
    }

    public static void main(String[] args) throws Exception {
        List<Student> students = List.of(
                new Student("Riya", "CSE", 82), new Student("Meera", "IT", 50),
                new Student("Kabir", "IT", 44), new Student("Aman", "CSE", 76));

        List<String> names = students.stream().map(s -> s.name).collect(Collectors.toList());
        Set<String> departments = students.stream().map(s -> s.department).collect(Collectors.toSet());
        String classList = names.stream().collect(Collectors.joining(", "));
        Map<String, List<Student>> groups = students.stream()
                .collect(Collectors.groupingBy(s -> s.department, TreeMap::new, Collectors.toList()));
        Map<Boolean, List<Student>> results = students.stream()
                .collect(Collectors.partitioningBy(s -> s.marks >= 50));
        DoubleSummaryStatistics marks = students.stream()
                .collect(Collectors.summarizingDouble(s -> s.marks));

        System.out.println("Class list: " + classList);
        System.out.println("Departments: " + new TreeSet<>(departments));
        System.out.println("By department: " + groups);
        System.out.println("Passed: " + results.get(true));
        System.out.println("Failed: " + results.get(false));
        System.out.println("Lowest: " + marks.getMin() + ", highest: " + marks.getMax());
        String summary = "Students: " + marks.getCount() + ", passed: " + results.get(true).size()
                + ", average marks: " + marks.getAverage();
        System.out.println(summary);
        LabDb.saveResult(19, summary);
    }
}
