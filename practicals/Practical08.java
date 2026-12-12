import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Practical08 {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        AtomicInteger completed = new AtomicInteger();
        try {
            for (int i = 1; i <= 5; i++) {
                int ticket = i;
                pool.submit(() -> {
                    String worker = Thread.currentThread().getName();
                    System.out.println("Ticket " + ticket + " handled by " + worker);
                    completed.incrementAndGet();
                });
            }
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Some tickets are still pending");
            }
        } finally {
            if (!pool.isTerminated()) pool.shutdownNow();
        }

        String summary = "Tickets completed: " + completed.get();
        System.out.println(summary);
        LabDb.saveResult(8, summary);
    }
}
