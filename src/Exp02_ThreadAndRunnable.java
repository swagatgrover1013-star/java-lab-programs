/**
 * Experiment 2: Creating Threads using Thread and Runnable.
 * Task A extends Thread; Task B implements Runnable.
 * Both are started with start() and run their loops concurrently with main.
 */
public class Exp02_ThreadAndRunnable {

    // Way 1: extend Thread and override run()
    static class NumberPrinter extends Thread {
        NumberPrinter(String name) { super(name); }

        @Override public void run() {
            for (int i = 1; i <= 5; i++) {
                System.out.println("[" + getName() + "] number " + i);
                pause(100);
            }
            System.out.println("[" + getName() + "] finished");
        }
    }

    // Way 2: implement Runnable and pass it to a Thread object
    static class LetterPrinter implements Runnable {
        @Override public void run() {
            String name = Thread.currentThread().getName();
            for (char c = 'A'; c <= 'E'; c++) {
                System.out.println("    [" + name + "] letter " + c);
                pause(130);
            }
            System.out.println("    [" + name + "] finished");
        }
    }

    static void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Main thread name: " + Thread.currentThread().getName());

        Thread t1 = new NumberPrinter("Thread-Subclass");
        Thread t2 = new Thread(new LetterPrinter(), "Runnable-Task");
        // Runnable is a functional interface, so a lambda also works:
        Thread t3 = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("        [" + Thread.currentThread().getName() + "] tick " + i);
                pause(170);
            }
        }, "Lambda-Runnable");

        System.out.println("Starting threads with start() ...\n");
        t1.start();      // start() creates a new call stack; calling run() directly would NOT
        t2.start();
        t3.start();

        for (int i = 1; i <= 3; i++) {
            System.out.println("<main> doing its own work " + i);
            pause(150);
        }

        t1.join();
        t2.join();
        t3.join();

        System.out.println("\nAll threads done. Lines above are interleaved, which shows concurrent execution.");
        System.out.println("Note: calling run() directly executes in the CURRENT thread:");
        new Thread(() -> System.out.println("  run() executed by: " + Thread.currentThread().getName()),
                "never-started").run();
    }
}
