import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class FoodDispatcher {
    enum Station { KITCHEN, DRINKS }

    enum Item {
        SANDWICH("Sandwich", Station.KITCHEN),
        HOT_COFFEE("Hot coffee", Station.KITCHEN),
        LEMONADE("Lemonade", Station.DRINKS),
        COLD_COFFEE("Cold coffee", Station.DRINKS);

        final String nameOnMenu;
        final Station station;

        Item(String nameOnMenu, Station station) {
            this.nameOnMenu = nameOnMenu;
            this.station = station;
        }
    }

    static class Order {
        final int id;
        final Item item;
        final int quantity;
        final boolean served;

        Order(int id, Item item, int quantity, boolean served) {
            if (item == null || quantity < 1 || quantity > 20) {
                throw new IllegalArgumentException("Choose a menu item and a quantity from 1 to 20.");
            }
            this.id = id;
            this.item = item;
            this.quantity = quantity;
            this.served = served;
        }

        public String toString() {
            return "#" + id + " " + item.nameOnMenu + " x " + quantity;
        }
    }

    private static final String HEADER = "id,item,quantity,status";
    private final Path file;
    private List<Order> orders = new ArrayList<>();

    FoodDispatcher(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.notExists(this.file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(this.file)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("Unexpected header in " + file);
            }
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                int id = orders.size() + 1;
                if (fields.length != 4 || !fields[0].equals(String.valueOf(id))
                        || !(fields[3].equals("WAITING") || fields[3].equals("SERVED"))) {
                    throw new IOException("Invalid order on line " + (id + 1));
                }
                try {
                    Item item = Item.valueOf(fields[1]);
                    int quantity = Integer.parseInt(fields[2]);
                    orders.add(new Order(id, item, quantity, fields[3].equals("SERVED")));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid item or quantity on line " + (id + 1), e);
                }
            }
        }
    }

    // Finish writing the new list before replacing the previous file.
    private void save(List<Order> updated) throws IOException {
        Path temp = Files.createTempFile(file.getParent(), "orders-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                writer.write(HEADER);
                writer.newLine();
                for (Order order : updated) {
                    String status = order.served ? "SERVED" : "WAITING";
                    writer.write(order.id + "," + order.item + "," + order.quantity + "," + status);
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            orders = updated;
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    Order place(Item item, int quantity) throws IOException {
        Order order = new Order(orders.size() + 1, item, quantity, false);
        List<Order> updated = new ArrayList<>(orders);
        updated.add(order);
        save(updated);
        return order;
    }

    Queue<Order> waiting(Station station) {
        Queue<Order> queue = new ArrayDeque<>();
        for (Order order : orders) {
            if (!order.served && order.item.station == station) {
                queue.add(order);
            }
        }
        return queue;
    }

    Order serve(Station station) throws IOException {
        Order next = waiting(station).peek();
        if (next == null) {
            return null;
        }
        Order served = new Order(next.id, next.item, next.quantity, true);
        List<Order> updated = new ArrayList<>(orders);
        updated.set(next.id - 1, served);
        save(updated);
        return served;
    }

    String report() {
        long served = orders.stream().filter(order -> order.served).count();
        int items = orders.stream().mapToInt(order -> order.quantity).sum();
        return "Orders: " + orders.size() + " | Served: " + served
                + " | Waiting: " + (orders.size() - served) + " | Items ordered: " + items;
    }

    private void showQueues() {
        for (Station station : Station.values()) {
            Queue<Order> queue = waiting(station);
            System.out.println(station + ": " + (queue.isEmpty() ? "Empty" : queue));
        }
    }

    private static int readChoice(Scanner input, String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {
                return 0;
            }
            try {
                int n = Integer.parseInt(input.nextLine().trim());
                if (n >= 0 && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) {
                // The same prompt below handles both text and out-of-range numbers.
            }
            System.out.println("Enter a whole number from 0 to " + max + ".");
        }
    }

    private void run(Scanner input) throws IOException {
        Item[] menu = Item.values();
        while (true) {
            System.out.println("\n1. New order   2. View queues   3. Serve kitchen");
            System.out.println("4. Serve drinks   5. Report   0. Exit");
            int choice = readChoice(input, "Choice: ", 5);
            if (choice == 0) {
                return;
            } else if (choice == 1) {
                for (int i = 0; i < menu.length; i++) {
                    System.out.println((i + 1) + ". " + menu[i].nameOnMenu);
                }
                int number = readChoice(input, "Item (0 to cancel): ", menu.length);
                if (number == 0) continue;
                int quantity = readChoice(input, "Quantity 1-20 (0 to cancel): ", 20);
                if (quantity == 0) continue;
                Order order = place(menu[number - 1], quantity);
                System.out.println(order + " sent to " + order.item.station);
            } else if (choice == 2) {
                showQueues();
            } else if (choice == 3 || choice == 4) {
                Order order = serve(choice == 3 ? Station.KITCHEN : Station.DRINKS);
                System.out.println(order == null ? "No waiting orders here." : "Served " + order);
            } else {
                System.out.println(report());
            }
        }
    }

    private static void demo() throws IOException {
        Path folder = Files.createTempDirectory("dispatcher-demo-");
        Path file = folder.resolve("demo.csv");
        try {
            FoodDispatcher cafe = new FoodDispatcher(file);
            cafe.place(Item.HOT_COFFEE, 2);
            cafe.place(Item.LEMONADE, 1);
            cafe.place(Item.SANDWICH, 3);
            cafe.showQueues();
            System.out.println("Served " + cafe.serve(Station.KITCHEN));
            System.out.println("After reopening the file:");
            FoodDispatcher reopened = new FoodDispatcher(file);
            reopened.showQueues();
            System.out.println(reopened.report());
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
        }
    }

    public static void main(String[] args) {
        try {
            if (args.length == 1 && args[0].equals("--demo")) {
                demo();
            } else if (args.length == 0) {
                FoodDispatcher cafe = new FoodDispatcher(Paths.get("dispatcher-orders.csv"));
                cafe.run(new Scanner(System.in));
            } else {
                System.err.println("Usage: java FoodDispatcher [--demo]");
                System.exit(1);
            }
        } catch (IOException e) {
            System.err.println("Order file error: " + e.getMessage());
            System.exit(1);
        }
    }
}
