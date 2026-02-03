import java.util.*;

public class Partition {
    private final String name;
    // simple in-memory queue
    private final Queue<Message> queue = new LinkedList<>();

    // for tracking unacked messages if needed
    private final Map<String, Message> inFlight = new HashMap<>();

    public Partition(String name) {
        this.name = name;
    }

    public synchronized void enqueue(Message message) {
        queue.offer(message);
        notifyAll(); // wake up any waiting consumers
    }

    public synchronized Message dequeue() throws InterruptedException {
        while (queue.isEmpty()) {
            wait(); // block consumer until a message is available
        }
        Message msg = queue.poll();
        inFlight.put(msg.getId(), msg);
        return msg;
    }

    public synchronized void ack(String messageId) {
        inFlight.remove(messageId);
        // we could also track success metrics here
    }

    public synchronized void nack(String messageId) {
        Message msg = inFlight.remove(messageId);
        if (msg != null) {
            // requeue for retry
            queue.offer(msg);
            notifyAll();
        }
    }
}