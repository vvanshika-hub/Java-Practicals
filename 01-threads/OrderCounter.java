public class OrderCounter {
    private String order;
    private boolean closed;

    synchronized boolean put(String item) throws InterruptedException {
        while (order != null && !closed) {
            wait();
        }
        if (closed) {
            return false;
        }
        order = item;
        System.out.println("Ready: " + order);
        notify(); // Only the server can be waiting here.
        return true;
    }

    synchronized String take() throws InterruptedException {
        while (order == null && !closed) {
            wait();
        }
        String item = order;
        order = null;
        if (item != null) {
            System.out.println("Served: " + item);
            notify();
        }
        return item;
    }

    synchronized void close() {
        closed = true;
        notifyAll();
    }

    public static void main(String[] args) throws InterruptedException {
        OrderCounter counter = new OrderCounter();
        String[] items = {"Tea", "Sandwich", "Coffee"};

        Thread cook = new Thread(() -> {
            try {
                for (String item : items) {
                    if (!counter.put(item)) {
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                counter.close();
            }
        });

        Thread server = new Thread(() -> {
            try {
                int served = 0;
                while (counter.take() != null) {
                    served++;
                }
                System.out.println("Total served: " + served);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                counter.close();
            }
        });

        server.start();
        cook.start();
        cook.join();
        server.join();
        System.out.println("Counter closed");
    }
}
