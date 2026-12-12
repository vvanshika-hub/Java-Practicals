import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class DispatcherTest {
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void rejectQuantity(FoodDispatcher cafe, int quantity) throws IOException {
        try {
            cafe.place(FoodDispatcher.Item.SANDWICH, quantity);
            throw new AssertionError("Accepted invalid quantity " + quantity);
        } catch (IllegalArgumentException expected) {
            // The order must be rejected before the file is changed.
        }
    }

    public static void main(String[] args) throws IOException {
        FoodDispatcher.Station kitchen = FoodDispatcher.Station.KITCHEN;
        FoodDispatcher.Station drinks = FoodDispatcher.Station.DRINKS;
        Path folder = Files.createTempDirectory("dispatcher-test-");
        Path file = folder.resolve("orders.csv");
        try {
            FoodDispatcher cafe = new FoodDispatcher(file);
            check(cafe.serve(kitchen) == null, "Empty queue");
            rejectQuantity(cafe, 0);
            rejectQuantity(cafe, 21);
            check(Files.notExists(file), "Invalid orders wrote a file");

            cafe.place(FoodDispatcher.Item.HOT_COFFEE, 2);
            cafe.place(FoodDispatcher.Item.LEMONADE, 1);
            cafe.place(FoodDispatcher.Item.SANDWICH, 3);
            check(cafe.waiting(kitchen).size() == 2, "Kitchen routing");
            check(cafe.waiting(drinks).size() == 1, "Drinks routing");
            check(cafe.serve(kitchen).id == 1, "Kitchen FIFO");

            FoodDispatcher reopened = new FoodDispatcher(file);
            check(reopened.report().equals("Orders: 3 | Served: 1 | Waiting: 2 | Items ordered: 6"),
                    "Incorrect totals after restart");
            check(reopened.serve(kitchen).id == 3, "Served order reappeared");
            check(reopened.serve(drinks).id == 2, "Wrong drinks order");
            check(reopened.serve(drinks) == null, "Served twice");
            check(reopened.place(FoodDispatcher.Item.COLD_COFFEE, 20).id == 4, "Next order ID");

            Files.write(file, Arrays.asList("id,item,quantity,status", "1,SANDWICH,bad,WAITING"));
            byte[] before = Files.readAllBytes(file);
            try {
                new FoodDispatcher(file);
                throw new AssertionError("Accepted invalid CSV");
            } catch (IOException expected) {
                check(Arrays.equals(before, Files.readAllBytes(file)), "Damaged CSV was overwritten");
            }
            System.out.println("All dispatcher tests passed.");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
        }
    }
}
