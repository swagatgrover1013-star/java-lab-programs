/**
 * Experiment 5: Race condition and synchronization.
 * A shared BankAccount is updated by 4 threads (2 depositors, 2 withdrawers).
 * Without synchronization the final balance is wrong; with synchronized methods it is always correct.
 */
public class Exp05_RaceCondition {

    interface Account {
        void deposit(int amount);
        void withdraw(int amount);
        int getBalance();
    }

    /** NOT thread-safe: balance = balance + amount is read-modify-write, i.e. three steps. */
    static class UnsafeAccount implements Account {
        private int balance;
        UnsafeAccount(int initial) { balance = initial; }
        public void deposit(int amount)  { balance = balance + amount; }
        public void withdraw(int amount) { balance = balance - amount; }
        public int getBalance() { return balance; }
    }

    /** Thread-safe: only one thread at a time can run a synchronized method on the same object. */
    static class SafeAccount implements Account {
        private int balance;
        SafeAccount(int initial) { balance = initial; }
        public synchronized void deposit(int amount)  { balance = balance + amount; }
        public synchronized void withdraw(int amount) { balance = balance - amount; }
        public synchronized int getBalance() { return balance; }
    }

    static final int INITIAL = 10_000;
    static final int OPS = 100_000;       // operations per thread

    static int runTest(Account acc) throws InterruptedException {
        Thread d1 = new Thread(() -> { for (int i = 0; i < OPS; i++) acc.deposit(1); });
        Thread d2 = new Thread(() -> { for (int i = 0; i < OPS; i++) acc.deposit(1); });
        Thread w1 = new Thread(() -> { for (int i = 0; i < OPS; i++) acc.withdraw(1); });
        Thread w2 = new Thread(() -> { for (int i = 0; i < OPS; i++) acc.withdraw(1); });
        d1.start(); d2.start(); w1.start(); w2.start();
        d1.join(); d2.join(); w1.join(); w2.join();
        return acc.getBalance();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Initial balance = " + INITIAL);
        System.out.println("2 threads deposit Rs 1 x " + OPS + ", 2 threads withdraw Rs 1 x " + OPS);
        System.out.println("Expected final balance = " + INITIAL + "\n");

        System.out.println("--- WITHOUT synchronization ---");
        int wrong = 0;
        for (int run = 1; run <= 5; run++) {
            long t = System.nanoTime();
            int bal = runTest(new UnsafeAccount(INITIAL));
            if (bal != INITIAL) wrong++;
            System.out.printf("  run %d: balance = %6d  %s  (%d ms)%n", run, bal,
                    bal == INITIAL ? "correct" : "WRONG (off by " + Math.abs(INITIAL - bal) + ")",
                    (System.nanoTime() - t) / 1_000_000);
        }
        System.out.println("  inconsistent results in " + wrong + " of 5 runs");

        System.out.println("\n--- WITH synchronized methods ---");
        for (int run = 1; run <= 5; run++) {
            long t = System.nanoTime();
            int bal = runTest(new SafeAccount(INITIAL));
            System.out.printf("  run %d: balance = %6d  %s  (%d ms)%n", run, bal,
                    bal == INITIAL ? "correct" : "WRONG", (System.nanoTime() - t) / 1_000_000);
        }

        System.out.println("\nWhy: two threads can both read the same old balance, each add/subtract,");
        System.out.println("and the second write overwrites the first (a lost update). synchronized");
        System.out.println("makes the read-modify-write atomic and also makes the change visible to other threads.");
    }
}
