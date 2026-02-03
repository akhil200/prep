package pullBased;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MessageBrokerService {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public Topic createTopic(String name) {
        return topics.computeIfAbsent(name, Topic::new);
    }

    public void publish(String topicName, String payload) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("No such topic");
        topic.publish(payload);
    }

    public void subscribe(String topicName, Subscriber subscriber) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("No such topic");
        topic.subscribe(subscriber);
    }

    public Message poll(String topicName, Subscriber subscriber, long timeoutMillis) throws InterruptedException {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("No such topic");
        return topic.poll(subscriber, timeoutMillis);
    }

    public void resetOffset(String topicName, Subscriber subscriber, long offset) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("No such topic");
        topic.resetOffset(subscriber, offset);
    }
}
