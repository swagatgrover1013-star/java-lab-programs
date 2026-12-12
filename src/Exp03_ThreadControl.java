/**
 * Experiment 3: Thread control using sleep(), join() and interrupt().
 *  - Downloader : sleeps between chunks (sleep)
 *  - Calculator : computes a sum, main waits for it with join()
 *  - Sleeper    : goes into a long sleep and is woken early by interrupt()
 */
public class Exp03_ThreadControl {

    static long start = System.currentTimeMillis();

    static void log(String msg) {
        System.out.printf("[%5d ms] %-11s %s%n", System.currentTimeMillis() - start,
                Thread.currentThread().getName(), msg);
    }

    public static void main(String[] args) throws InterruptedException {
        Thread downloader = new Thread(() -> {
            for (int part = 1; part <= 3; part++) {
                log("downloading part " + part + "/3, sleep(300)");
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    log("interrupted!");
                    return;
                }
            }
            log("download complete");
        }, "Downloader");

        Thread calculator = new Thread(() -> {
            long sum = 0;
            for (int i = 1; i <= 1_000_000; i++) sum += i;
            try { Thread.sleep(200); } catch (InterruptedException ignored) { }
            log("sum 1..1,000,000 = " + sum);
        }, "Calculator");

        Thread sleeper = new Thread(() -> {
            log("going to sleep for 10 seconds ...");
            try {
                Thread.sleep(10_000);
                log("woke up normally");            // never printed
            } catch (InterruptedException e) {
                log("InterruptedException caught -> woke up early");
                log("interrupt flag after catch = " + Thread.currentThread().isInterrupted()
                        + " (cleared when the exception is thrown)");
            }
            log("cleaning up and exiting");
        }, "Sleeper");

        log("starting all three threads");
        downloader.start();
        calculator.start();
        sleeper.start();

        // join(): main waits for Calculator first, then Downloader, so the completion order is controlled
        log("join() on Calculator ...");
        calculator.join();
        log("Calculator has finished (isAlive=" + calculator.isAlive() + ")");

        log("join() on Downloader ...");
        downloader.join();
        log("Downloader has finished");

        // interrupt(): Sleeper is still sleeping, wake it up
        log("Sleeper isAlive=" + sleeper.isAlive() + ", state=" + sleeper.getState() + " -> calling interrupt()");
        sleeper.interrupt();
        sleeper.join();
        log("Sleeper has finished");

        // join(timeout): wait at most a fixed time
        Thread slow = new Thread(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) { log("slow task interrupted"); }
        }, "SlowTask");
        slow.start();
        slow.join(250);
        log("join(250) returned; SlowTask still alive? " + slow.isAlive());
        slow.interrupt();
        slow.join();

        log("main ends - total time ~ " + (System.currentTimeMillis() - start) + " ms instead of 10+ s");
    }
}
