import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

public class MarksRegister {
    static Map<Integer, Integer> readMarks(Path file) throws IOException {
        Map<Integer, Integer> marks = new TreeMap<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!"roll,marks".equals(reader.readLine())) {
                throw new IOException("First line must be roll,marks");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split(",", -1);
                try {
                    if (fields.length != 2) {
                        throw new IllegalArgumentException("expected two fields");
                    }
                    int roll = Integer.parseInt(fields[0].trim());
                    int score = Integer.parseInt(fields[1].trim());
                    if (roll <= 0 || score < 0 || score > 100) {
                        throw new IllegalArgumentException("roll or marks out of range");
                    }
                    if (marks.containsKey(roll)) {
                        throw new IllegalArgumentException("duplicate roll number");
                    }
                    marks.put(roll, score);
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping line " + lineNumber + " (" + e.getMessage() + ")");
                }
            }
        }
        return marks;
    }

    static void writeResults(Path file, Map<Integer, Integer> marks) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW)) {
            writer.write("roll,marks,result");
            writer.newLine();
            for (Map.Entry<Integer, Integer> row : marks.entrySet()) {
                String result = row.getValue() >= 40 ? "Pass" : "Fail";
                writer.write(row.getKey() + "," + row.getValue() + "," + result);
                writer.newLine();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path input;
        Path output;
        if (args.length == 0) {
            Path folder = Files.createTempDirectory("marks-");
            input = folder.resolve("marks.csv");
            output = folder.resolve("results.csv");
            Files.write(input, Arrays.asList("roll,marks", "103,40", "101,95", "102,39",
                    "104,110", "103,80", "105,absent"));
        } else if (args.length == 2) {
            input = Paths.get(args[0]);
            output = Paths.get(args[1]);
        } else {
            System.err.println("Usage: java MarksRegister [input.csv new-output.csv]");
            System.exit(1);
            return;
        }

        Map<Integer, Integer> marks = readMarks(input);
        writeResults(output, marks);
        System.out.println("Saved " + marks.size() + " results to " + output.toAbsolutePath());
        Files.readAllLines(output).forEach(System.out::println);
    }
}
