import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Practical09 {
    public static void main(String[] args) throws Exception {
        ScheduledExecutorService pool = Executors.newScheduledThreadPool(3);
        String summary;
        try {
            int number = 5;
            Callable<Integer> factorialTask = () -> {
                int product = 1;
                for (int i = 2; i <= number; i++) {
                    product *= i;
                }
                return product;
            };
            Future<Integer> square = pool.submit(() -> number * number);
            Future<Integer> sum = pool.submit(() -> 10 + 20);
            Future<Integer> factorial = pool.submit(factorialTask);
            Future<String> reminder = pool.schedule(() -> "Scheduled task executed",
                    200, TimeUnit.MILLISECONDS);

            summary = "Square: " + square.get() + " | Sum: " + sum.get()
                    + " | Factorial: " + factorial.get() + " | " + reminder.get();
        } finally {
            pool.shutdown();
        }
        System.out.println(summary);
        LabDb.saveResult(9, summary);
    }
}
