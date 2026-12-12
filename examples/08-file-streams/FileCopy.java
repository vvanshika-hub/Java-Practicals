import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StreamTokenizer;

public class FileCopy {
    static void copyBytes(File source, File target) throws IOException {
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
        }
    }

    static void showStock(File file) throws IOException {
        try (FileReader reader = new FileReader(file)) {
            StreamTokenizer tokens = new StreamTokenizer(reader);
            int total = 0;
            while (tokens.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokens.ttype == StreamTokenizer.TT_WORD) {
                    System.out.print(tokens.sval + ": ");
                } else if (tokens.ttype == StreamTokenizer.TT_NUMBER) {
                    int quantity = (int) tokens.nval;
                    System.out.println(quantity);
                    total += quantity;
                }
            }
            System.out.println("Total units: " + total);
        }
    }

    public static void main(String[] args) throws IOException {
        File original = File.createTempFile("stock-", ".txt");
        original.deleteOnExit();
        File copy = File.createTempFile("stock-copy-", ".txt");
        copy.deleteOnExit();

        try (FileWriter writer = new FileWriter(original)) {
            writer.write("Pens 12\nPencils 8\nNotebooks 5\n");
        }
        copyBytes(original, copy);
        showStock(copy);
    }
}
