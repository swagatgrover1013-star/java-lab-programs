import java.util.LinkedList;
import java.util.Queue;

/**
 * Experiment 7: Producer-Consumer using wait(), notify() and notifyAll().
 * A bounded buffer (capacity 3) is shared by one producer and one consumer.
 * The producer waits when the buffer is full; the consumer waits when it is empty.
 */
public class Exp07_ProducerConsumer {

    static class BoundedBuffer {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacity;
        private boolean closed = false;

        BoundedBuffer(int capacity) { this.capacity = capacity; }

        public synchronized void put(int item) throws InterruptedException {
            while (queue.size() == capacity) {              // loop guards against spurious wake-ups
                System.out.println("   Producer WAITING - buffer FULL " + queue);
                wait();                                      // releases the lock while waiting
            }
            queue.add(item);
            System.out.println("Produced " + item + "  -> buffer " + queue + " (" + queue.size() + "/" + capacity + ")");
            notify();                                        // wake the waiting consumer
        }

        /** Returns null when the buffer is closed and empty. */
        public synchronized Integer take() throws InterruptedException {
            while (queue.isEmpty() && !closed) {
                System.out.println("   Consumer WAITING - buffer EMPTY");
                wait();
            }
            if (queue.isEmpty()) return null;                // closed and nothing left
            int item = queue.poll();
            System.out.println("Consumed " + item + "  -> buffer " + queue + " (" + queue.size() + "/" + capacity + ")");
            notify();                                        // wake the waiting producer
            return item;
        }

        public synchronized void close() {
            closed = true;
            notifyAll();                                     // wake EVERY waiting thread so they can exit
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BoundedBuffer buffer = new BoundedBuffer(3);
        int items = 8;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= items; i++) {
                    buffer.put(i);
                    Thread.sleep(i <= 5 ? 30 : 250);        // fast at first (fills buffer), then slow (empties it)
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            buffer.close();
            System.out.println("Producer done, buffer closed");
        }, "Producer");

        Thread consumer = new Thread(() -> {
            int count = 0, sum = 0;
            try {
                Integer item;
                while ((item = buffer.take()) != null) {
                    count++;
                    sum += item;
                    Thread.sleep(120);                       // consumer is slower than the early producer
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("Consumer done: consumed " + count + " items, sum = " + sum
                    + " (expected " + items + " items, sum = " + items * (items + 1) / 2 + ")");
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }
}
