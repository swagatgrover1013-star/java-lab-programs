/**
 * Experiment 4: Thread lifecycle and state observation, daemon threads and priorities.
 * States observed with getState(): NEW, RUNNABLE, TIMED_WAITING, WAITING, BLOCKED, TERMINATED.
 */
public class Exp04_ThreadLifecycle {

    static final Object LOCK = new Object();
    static volatile boolean keepRunning = true;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Part 1: Lifecycle states ===");

        Thread worker = new Thread(() -> {
            System.out.println("  inside run(): state = " + Thread.currentThread().getState());
            while (keepRunning) { /* busy work -> RUNNABLE */ }
            try {
                Thread.sleep(400);                              // -> TIMED_WAITING
                synchronized (LOCK) { LOCK.wait(); }            // -> WAITING
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            synchronized (LOCK) { /* may be BLOCKED waiting for the monitor */ }
        }, "Worker");

        System.out.println("  after new Thread()      : " + worker.getState());   // NEW
        worker.start();
        Thread.sleep(100);
        System.out.println("  while busy looping      : " + worker.getState());   // RUNNABLE
        keepRunning = false;
        Thread.sleep(100);
        System.out.println("  during sleep(400)       : " + worker.getState());   // TIMED_WAITING
        Thread.sleep(500);
        System.out.println("  during LOCK.wait()      : " + worker.getState());   // WAITING

        synchronized (LOCK) {
            LOCK.notify();                    // worker wakes but must re-acquire LOCK, which main holds
            Thread.sleep(100);
            System.out.println("  needs lock held by main : " + worker.getState());  // BLOCKED
        }
        worker.join();
        System.out.println("  after run() completes   : " + worker.getState());   // TERMINATED

        System.out.println("\n=== Part 2: Daemon thread ===");
        Thread daemon = new Thread(() -> {
            int beat = 0;
            while (true) {
                System.out.println("  [daemon] heartbeat " + (++beat));
                try { Thread.sleep(150); } catch (InterruptedException e) { return; }
            }
        }, "Heartbeat");
        daemon.setDaemon(true);               // must be called BEFORE start()
        System.out.println("  isDaemon = " + daemon.isDaemon() + ", main isDaemon = " + Thread.currentThread().isDaemon());
        daemon.start();
        try {
            daemon.setDaemon(false);
        } catch (IllegalThreadStateException e) {
            System.out.println("  setDaemon() after start() -> IllegalThreadStateException");
        }

        System.out.println("\n=== Part 3: Thread priorities ===");
        System.out.println("  MIN=" + Thread.MIN_PRIORITY + " NORM=" + Thread.NORM_PRIORITY + " MAX=" + Thread.MAX_PRIORITY);
        Thread low = new Thread(() -> countFor("LowPriority"), "LowPriority");
        Thread high = new Thread(() -> countFor("HighPriority"), "HighPriority");
        Thread normal = new Thread(() -> countFor("NormPriority"), "NormPriority");
        low.setPriority(Thread.MIN_PRIORITY);
        high.setPriority(Thread.MAX_PRIORITY);
        System.out.println("  " + low.getName() + "=" + low.getPriority() + ", " + normal.getName() + "="
                + normal.getPriority() + ", " + high.getName() + "=" + high.getPriority());
        low.start(); normal.start(); high.start();
        low.join(); normal.join(); high.join();
        System.out.println("  (Priority is only a hint to the OS scheduler; on multi-core machines the");
        System.out.println("   counts are often similar, so programs must never depend on priorities.)");

        System.out.println("\nmain() ends now -> JVM exits even though the daemon thread is still looping.");
    }

    static void countFor(String name) {
        long end = System.currentTimeMillis() + 200, count = 0;
        while (System.currentTimeMillis() < end) count++;
        System.out.printf("  %-12s counted %,d in 200 ms%n", name, count);
    }
}
