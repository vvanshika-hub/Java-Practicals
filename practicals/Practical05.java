public class Practical05 {
    static class Counter {
        private int count;

        synchronized void increment() {
            count++;
        }
    }

    public static void main(String[] args) throws Exception {
        Counter counter = new Counter();
        Runnable countEntries = () -> {
            for (int i = 0; i < 1000; i++) {
                counter.increment();
            }
        };
        Thread first = new Thread(countEntries);
        Thread second = new Thread(countEntries);
        first.start();
        second.start();
        first.join();
        second.join();

        String summary = "Final count: " + counter.count;
        System.out.println(summary);
        LabDb.saveResult(5, summary);
    }
}
