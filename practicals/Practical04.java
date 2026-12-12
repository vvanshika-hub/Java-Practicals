public class Practical04 {
    static class Worker extends Thread {
        Thread.State running;

        @Override
        public void run() {
            running = getState();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Worker worker = new Worker();
        worker.setDaemon(true);
        worker.setPriority(Thread.MAX_PRIORITY);
        String details = "Daemon: " + worker.isDaemon() + " | Priority: " + worker.getPriority();
        Thread.State initial = worker.getState();
        worker.start();
        worker.join();

        String summary = initial + " -> " + worker.running + " -> " + worker.getState() + " | " + details;
        System.out.println(summary);
        LabDb.saveResult(4, summary);
    }
}
