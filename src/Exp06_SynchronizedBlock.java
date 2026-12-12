/**
 * Experiment 6: Synchronized block and multiple shared tasks.
 * A shared Store object has two INDEPENDENT operations: placing orders and restocking items.
 * Each operation has slow, non-critical work (validation, ~50 ms) and a tiny critical update.
 *
 * Version A: synchronized METHODS  -> the whole method is locked on 'this'.
 *            Orders and restocks block each other and the slow work runs one at a time.
 * Version B: synchronized BLOCKS   -> only the critical update is locked, and each operation
 *            uses its own lock object, so independent operations run in parallel.
 */
public class Exp06_SynchronizedBlock {

    interface Store {
        void placeOrder(int qty);
        void restock(int qty);
        String totals();
    }

    static void slowWork() {                 // simulates validation / logging / I/O (non-critical)
        try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    static class MethodLockedStore implements Store {
        private int ordered, stocked;

        public synchronized void placeOrder(int qty) {
            slowWork();                       // needlessly holds the lock during slow work
            ordered += qty;
        }
        public synchronized void restock(int qty) {
            slowWork();                       // also blocks orders, although data is independent
            stocked += qty;
        }
        public synchronized String totals() { return "ordered=" + ordered + ", stocked=" + stocked; }
    }

    static class BlockLockedStore implements Store {
        private int ordered, stocked;
        private final Object orderLock = new Object();   // separate locks for independent data
        private final Object stockLock = new Object();

        public void placeOrder(int qty) {
            slowWork();                       // runs concurrently, no lock held
            synchronized (orderLock) {        // only the critical section is protected
                ordered += qty;
            }
        }
        public void restock(int qty) {
            slowWork();
            synchronized (stockLock) {
                stocked += qty;
            }
        }
        public String totals() {
            synchronized (orderLock) {
                synchronized (stockLock) { return "ordered=" + ordered + ", stocked=" + stocked; }
            }
        }
    }

    static void runTest(String title, Store store) throws InterruptedException {
        int threadsPerOp = 4, callsPerThread = 5;
        Thread[] threads = new Thread[threadsPerOp * 2];
        for (int i = 0; i < threadsPerOp; i++) {
            threads[i] = new Thread(() -> { for (int k = 0; k < callsPerThread; k++) store.placeOrder(1); });
            threads[threadsPerOp + i] = new Thread(() -> { for (int k = 0; k < callsPerThread; k++) store.restock(2); });
        }
        long t0 = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        long ms = System.currentTimeMillis() - t0;
        System.out.printf("%-34s %-26s time = %5d ms%n", title, store.totals(), ms);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("8 threads: 4 place orders (qty 1) and 4 restock (qty 2), 5 calls each.");
        System.out.println("Expected: ordered=20, stocked=40. Each call has 50 ms of non-critical work.\n");
        runTest("A) synchronized methods:", new MethodLockedStore());
        runTest("B) synchronized blocks (2 locks):", new BlockLockedStore());

        System.out.println("\nComparison:");
        System.out.println("  - Both versions give the correct totals, so both are thread-safe.");
        System.out.println("  - A: 40 calls x 50 ms run one after another (~2000 ms): one lock covers everything.");
        System.out.println("  - B: slow work runs in parallel; only the '+=' is serialised (~250 ms).");
        System.out.println("  - Keep critical sections small, and use separate locks for independent data.");
    }
}
