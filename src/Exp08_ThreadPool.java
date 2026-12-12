import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Experiment 8: ExecutorService and thread pool.
 * A fixed pool of 3 threads runs 6 Runnable tasks; the same threads are reused.
 */
public class Exp08_ThreadPool {

    static final DateTimeFormatter T = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    static class ReportTask implements Runnable {
        private final int id;
        ReportTask(int id) { this.id = id; }

        @Override public void run() {
            String thread = Thread.currentThread().getName();
            System.out.println(LocalTime.now().format(T) + "  Task " + id + " STARTED  on " + thread);
            try {
                Thread.sleep(300 + id * 50L);          // simulate work of different lengths
            } catch (InterruptedException e) {
                System.out.println("  Task " + id + " interrupted");
                Thread.currentThread().interrupt();
                return;
            }
            System.out.println(LocalTime.now().format(T) + "  Task " + id + " FINISHED on " + thread);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        System.out.println("Created fixed thread pool with 3 threads; submitting 6 tasks\n");

        for (int i = 1; i <= 6; i++) {
            pool.execute(new ReportTask(i));            // Runnable task
        }
        System.out.println("main: all tasks submitted (tasks 4-6 wait in the queue for a free thread)\n");

        pool.shutdown();                                // no new tasks accepted; queued tasks still run
        System.out.println("main: shutdown() called -> isShutdown=" + pool.isShutdown()
                + ", isTerminated=" + pool.isTerminated());
        try {
            pool.execute(new ReportTask(99));
        } catch (java.util.concurrent.RejectedExecutionException e) {
            System.out.println("main: task 99 rejected after shutdown()\n");
        }

        if (pool.awaitTermination(10, TimeUnit.SECONDS)) {    // block until all tasks finish
            System.out.println("\nmain: awaitTermination() -> all tasks completed, isTerminated=" + pool.isTerminated());
        } else {
            System.out.println("main: timeout - forcing shutdownNow()");
            pool.shutdownNow();
        }
        System.out.println("Only 3 thread names appear above: the pool reuses its threads.");
    }
}
