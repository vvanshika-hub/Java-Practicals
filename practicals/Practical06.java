public class Practical06 {
    static class Printer {
        private int pages;

        void print(String document) {
            System.out.println("Queued: " + document);
            // Keep all pages of one document together.
            synchronized (this) {
                for (int i = 1; i <= 3; i++) {
                    System.out.println(document + " page " + i);
                    pages++;
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Printer printer = new Printer();
        Thread first = new Thread(() -> printer.print("Notes"));
        Thread second = new Thread(() -> printer.print("Report"));
        first.start();
        second.start();
        first.join();
        second.join();

        String summary = "Pages printed: " + printer.pages;
        System.out.println(summary);
        LabDb.saveResult(6, summary);
    }
}
