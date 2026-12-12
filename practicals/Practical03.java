import java.util.concurrent.CountDownLatch;

public class Practical03 {
    static class Reminder extends Thread {
        final CountDownLatch started = new CountDownLatch(1);
        String status = "Pending";

        @Override
        public void run() {
            started.countDown();
            try {
                Thread.sleep(60000);
                status = "Sent";
            } catch (InterruptedException e) {
                status = "Cancelled";
                interrupt();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Reminder reminder = new Reminder();
        reminder.setName("Payment reminder");
        Thread payment = new Thread(() -> System.out.println("Payment received"), "Payment");
        reminder.start();
        reminder.started.await();
        payment.start();
        payment.join();
        reminder.interrupt();
        reminder.join();

        String summary = payment.getName() + " finished | " + reminder.getName() + ": " + reminder.status;
        System.out.println(summary);
        LabDb.saveResult(3, summary);
    }
}
