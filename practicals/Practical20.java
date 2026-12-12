import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Practical20 {
    static class Box<T> {
        private T value;

        void store(T item) {
            value = item;
        }

        T get() {
            return value;
        }
    }

    static <T> void copyTo(Box<? extends T> source, Box<? super T> target) {
        target.store(source.get());
    }

    static class Student {
        final int id;
        final String name;
        int marks;

        Student(int id, String name, int marks) {
            this.id = id;
            this.name = name;
            this.marks = marks;
        }
    }

    static void createSample(Path folder) throws IOException {
        Path input = folder.resolve("students.csv");
        try (FileWriter writer = new FileWriter(input.toFile(), StandardCharsets.UTF_8)) {
            writer.write("id,name,marks\n1,Aman,85\n2,Riya,92\n3,Karan,70\n4,Meera,105\n");
        }
        try (FileInputStream in = new FileInputStream(input.toFile());
             FileOutputStream out = new FileOutputStream(folder.resolve("backup.csv").toFile())) {
            in.transferTo(out);
        }
    }

    // Each row has three unquoted fields. A name may include spaces.
    static Student parseRow(String line) throws IOException {
        StreamTokenizer tokens = new StreamTokenizer(new StringReader(line));
        tokens.resetSyntax();
        tokens.wordChars(' ', 65535);
        tokens.ordinaryChar(',');
        String[] fields = new String[3];
        for (int i = 0; i < fields.length; i++) {
            if (i > 0 && tokens.nextToken() != ',') {
                throw new IllegalArgumentException("Missing comma");
            }
            if (tokens.nextToken() != StreamTokenizer.TT_WORD) {
                throw new IllegalArgumentException("Missing field");
            }
            fields[i] = tokens.sval.trim();
        }
        if (tokens.nextToken() != StreamTokenizer.TT_EOF) {
            throw new IllegalArgumentException("Extra field");
        }
        int id = Integer.parseInt(fields[0]);
        int marks = Integer.parseInt(fields[2]);
        if (id <= 0 || fields[1].isEmpty() || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Invalid ID, name or marks");
        }
        return new Student(id, fields[1], marks);
    }

    static List<Student> readStudents(Path input) throws IOException {
        List<Student> students = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(input.toFile(), StandardCharsets.UTF_8))) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                if (number == 1 && line.equalsIgnoreCase("id,name,marks")) {
                    continue;
                }
                try {
                    Student student = parseRow(line);
                    if (!ids.add(student.id)) {
                        throw new IllegalArgumentException("Duplicate ID");
                    }
                    students.add(student);
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping line " + number + ": " + e.getMessage());
                }
            }
        }
        return students;
    }

    static void export(Path output, List<Student> students) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardOpenOption.CREATE_NEW)) {
            writer.write("id,name,marks");
            writer.newLine();
            for (Student s : students) {
                writer.write(s.id + "," + s.name + "," + s.marks);
                writer.newLine();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path input, output;
        int id, newMarks;
        if (args.length == 0) {
            Path folder = Files.createTempDirectory("practical20-");
            createSample(folder);
            input = folder.resolve("students.csv");
            output = folder.resolve("updated_students.csv");
            id = 2;
            newMarks = 95;
        } else if (args.length == 4) {
            input = Path.of(args[0]);
            output = Path.of(args[1]);
            id = Integer.parseInt(args[2]);
            newMarks = Integer.parseInt(args[3]);
        } else {
            throw new IllegalArgumentException("Usage: java Practical20 [input.csv new.csv id marks]");
        }
        if (id <= 0 || newMarks < 0 || newMarks > 100) {
            throw new IllegalArgumentException("Use a positive ID and marks from 0 to 100.");
        }

        List<Student> students = readStudents(input);
        Box<Student> match = new Box<>();
        for (Student s : students) {
            if (s.id == id) {
                match.store(s);
                break;
            }
        }
        Student selected = match.get();
        if (selected == null) {
            throw new IllegalArgumentException("No valid student with ID " + id);
        }
        Box<Integer> previous = new Box<>();
        previous.store(selected.marks);
        Box<Number> oldMarks = new Box<>();
        copyTo(previous, oldMarks);
        selected.marks = newMarks;
        export(output, students);
        String summary = "Exported " + students.size() + " students. ID " + id
                + " changed from " + oldMarks.get() + " to " + newMarks;
        System.out.println(summary);
        System.out.println("Saved to " + output.toAbsolutePath());
        LabDb.saveResult(20, summary);
    }
}
