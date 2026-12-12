public class Practical02 {
    static class NumberThread extends Thread {
        int count;

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                System.out.println(getName() + ": " + i);
                count++;
            }
        }
    }

    static class LetterTask implements Runnable {
        int count;

        @Override
        public void run() {
            for (char ch = 'A'; ch <= 'E'; ch++) {
                System.out.println(Thread.currentThread().getName() + ": " + ch);
                count++;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        NumberThread numbers = new NumberThread();
        numbers.setName("Numbers");
        LetterTask letters = new LetterTask();
        Thread worker = new Thread(letters, "Letters");
        numbers.start();
        worker.start();
        numbers.join();
        worker.join();

        String summary = numbers.getName() + ": " + numbers.count
                + " | " + worker.getName() + ": " + letters.count;
        System.out.println(summary);
        LabDb.saveResult(2, summary);
    }
}
