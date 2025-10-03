package pullBased;

import java.util.*;

public class Topic {
    private final String name;
    private final List<Message> messages = new ArrayList<>();
    private final Map<Subscriber, Long> subscriberOffsets = new HashMap<>();

    public Topic(String name) { this.name = name; }

    public synchronized void publish(String payload) {
        Message message = new Message(messages.size(), payload);
        messages.add(message);
        notifyAll(); // Wake up all waiting subscribers
    }

    public synchronized void subscribe(Subscriber subscriber) {
        subscriberOffsets.putIfAbsent(subscriber, (long) messages.size()); // Start at "end"
    }

    // Poll (blocking, waits until a new message is available or timeout)
    public Message poll(Subscriber subscriber, long timeoutMillis) throws InterruptedException {
        long offset = subscriberOffsets.getOrDefault((Object) subscriber, (long) messages.size());
        long start = System.currentTimeMillis();

        while (offset >= messages.size()) {
            long remaining = timeoutMillis - (System.currentTimeMillis() - start);
            if (remaining <= 0) return null;
            wait(remaining);
            offset = subscriberOffsets.getOrDefault((Object) subscriber, (long) messages.size());
        }
        Message msg = messages.get((int) offset);
        subscriberOffsets.put(subscriber, offset + 1);
        return msg;
    }

    public synchronized void resetOffset(Subscriber subscriber, long newOffset) {
        if (newOffset < 0 || newOffset > messages.size()) throw new IllegalArgumentException("Invalid offset");
        subscriberOffsets.put(subscriber, newOffset);
        notifyAll(); // Wake up waiting subscribers so they see new offset
    }

    public String getName() { return name; }
}