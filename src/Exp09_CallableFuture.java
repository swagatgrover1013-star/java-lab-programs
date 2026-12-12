import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.*;

/**
 * Experiment 9: Callable, Future and ScheduledExecutorService.
 * Three Callable<Integer> tasks (factorial, square, sum) return results through Future.get().
 * A ScheduledExecutorService runs one task after a delay and another at a fixed rate.
 */
public class Exp09_CallableFuture {

    static final DateTimeFormatter T = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    static String now() { return LocalTime.now().format(T); }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        Callable<Integer> factorial = () -> {
            int n = 10, f = 1;
            for (int i = 2; i <= n; i++) f *= i;
            Thread.sleep(400);
            System.out.println("  factorial computed by " + Thread.currentThread().getName());
            return f;
        };
        Callable<Integer> square = () -> {
            Thread.sleep(200);
            System.out.println("  square computed by " + Thread.currentThread().getName());
            return 25 * 25;
        };
        Callable<Integer> sum = () -> {
            int s = 0;
            for (int i = 1; i <= 100; i++) s += i;
            Thread.sleep(300);
            System.out.println("  sum computed by " + Thread.currentThread().getName());
            return s;
        };

        System.out.println("=== Part 1: Callable<Integer> + Future.get() ===");
        Future<Integer> fFact = pool.submit(factorial);
        Future<Integer> fSq = pool.submit(square);
        Future<Integer> fSum = pool.submit(sum);
        System.out.println("  submitted; isDone right now? " + fFact.isDone() + ", " + fSq.isDone() + ", " + fSum.isDone());

        System.out.println("  10!            = " + fFact.get());          // blocks until ready
        System.out.println("  25^2           = " + fSq.get());
        System.out.println("  sum(1..100)    = " + fSum.get(1, TimeUnit.SECONDS));  // get with timeout
        System.out.println("  isDone now?      " + fFact.isDone() + ", " + fSq.isDone() + ", " + fSum.isDone());

        System.out.println("\n  invokeAll() on a list of Callables:");
        List<Callable<Integer>> cubes = List.of(() -> 2 * 2 * 2, () -> 3 * 3 * 3, () -> 4 * 4 * 4);
        List<Future<Integer>> cubeResults = pool.invokeAll(cubes);   // waits for all
        for (int i = 0; i < cubeResults.size(); i++) {
            System.out.println("    " + (i + 2) + "^3 = " + cubeResults.get(i).get());
        }

        System.out.println("\n  Exception inside a Callable is wrapped in ExecutionException:");
        Future<Integer> bad = pool.submit(() -> Integer.parseInt("12a"));   // throws NumberFormatException
        try {
            bad.get();
        } catch (ExecutionException e) {
            System.out.println("    caught: " + e.getCause());
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Part 2: ScheduledExecutorService ===");
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        System.out.println("  " + now() + "  scheduling a task with a 2-second delay");
        ScheduledFuture<Integer> delayed = scheduler.schedule(() -> {
            System.out.println("  " + now() + "  delayed task running on " + Thread.currentThread().getName());
            return new BigInteger("2").pow(10).intValue();
        }, 2, TimeUnit.SECONDS);

        CountDownLatch threeTicks = new CountDownLatch(3);
        ScheduledFuture<?> ticker = scheduler.scheduleAtFixedRate(() -> {
            System.out.println("  " + now() + "  fixed-rate reminder (every 500 ms)");
            threeTicks.countDown();
        }, 0, 500, TimeUnit.MILLISECONDS);

        threeTicks.await();
        ticker.cancel(false);
        System.out.println("  " + now() + "  fixed-rate task cancelled after 3 runs");
        int delayedResult = delayed.get();                 // blocks until the delayed task has run
        System.out.println("  " + now() + "  delayed task result (2^10) = " + delayedResult);

        scheduler.shutdown();
        scheduler.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("  schedulers shut down");
    }
}
