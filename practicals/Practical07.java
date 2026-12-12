import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;

public class Practical07 {
    static class OrderCounter {
        private final Queue<String> orders = new ArrayDeque<>();
        private final int capacity = 3;
        private boolean closed;

        synchronized boolean put(String item) throws InterruptedException {
            while (orders.size() == capacity && !closed) {
                wait();
            }
            if (closed) return false;
            orders.add(item);
            System.out.println("Ready: " + item);
            notify(); // Only the server can be waiting for an order.
            return true;
        }

        synchronized String take() throws InterruptedException {
            while (orders.isEmpty() && !closed) {
                wait();
            }
            if (orders.isEmpty()) return null;
            String item = orders.remove();
            System.out.println("Served: " + item);
            notifyAll();
            return item;
        }

        synchronized void close() {
            closed = true;
            notifyAll();
        }
    }

    public static void main(String[] args) throws Exception {
        OrderCounter counter = new OrderCounter();
        String[] menu = {"Tea", "Sandwich", "Coffee", "Juice", "Toast"};
        ArrayList<String> served = new ArrayList<>();

        Thread cook = new Thread(() -> {
            try {
                for (String item : menu) {
                    if (!counter.put(item)) break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                counter.close();
            }
        });
        Thread server = new Thread(() -> {
            try {
                String item;
                while ((item = counter.take()) != null) {
                    served.add(item);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                counter.close();
            }
        });
        server.start();
        cook.start();
        cook.join();
        server.join();

        String summary = "Total served: " + served.size() + " " + served;
        System.out.println(summary);
        LabDb.saveResult(7, summary);
    }
}
