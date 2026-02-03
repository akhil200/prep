import java.util.*;
import java.util.concurrent.*;

public class Topic {
    private final String name;
    private final List<Message> messages = new ArrayList<>(); // Message history for replay
    private final Map<Subscriber, Long> subscriberOffsets = new ConcurrentHashMap<>();
    private final Set<Subscriber> subscribers = ConcurrentHashMap.newKeySet();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public Topic(String name) {
        this.name = name;
    }

    public synchronized void publish(String payload) {
        Message message = new Message(messages.size(), payload);
        messages.add(message);
        // Push new message to all subscribers in parallel
        for (Subscriber subscriber : subscribers) {
            long offset = subscriberOffsets.getOrDefault((Object) subscriber, (long) (messages.size() - 1));
            // Only push if subscriber is at current offset (not replaying)
            if (offset == messages.size() - 1) {
                executor.submit(() -> subscriber.onMessage(name, message));
                subscriberOffsets.put(subscriber, offset + 1);
            }
        }
    }

    public void subscribe(Subscriber subscriber) {
        subscribers.add(subscriber);
        subscriberOffsets.putIfAbsent(subscriber, (long) messages.size()); // Start at current (new messages only)
    }

    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
        subscriberOffsets.remove(subscriber);
    }

    // For replay: resend messages from a given offset to subscriber
    public void resetOffset(Subscriber subscriber, long newOffset) {
        if (newOffset < 0 || newOffset > messages.size()) throw new IllegalArgumentException("Invalid offset");
        subscriberOffsets.put(subscriber, newOffset);
        // Push all old messages (replay)
        for (long i = newOffset; i < messages.size(); i++) {
            Message message = messages.get((int) i);
            executor.submit(() -> subscriber.onMessage(name, message));
            subscriberOffsets.put(subscriber, i + 1);
        }
    }

    public String getName() {
        return name;
    }

    public void shutdown() {
        executor.shutdown();
    }
}
