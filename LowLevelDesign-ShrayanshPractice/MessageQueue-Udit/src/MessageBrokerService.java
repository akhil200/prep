import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class MessageBrokerService {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public Topic createTopic(String topicName) {
        return topics.computeIfAbsent(topicName, Topic::new);
    }

    public void publish(String topicName, String payload) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("Topic does not exist: " + topicName);
        topic.publish(payload);
    }

    public void subscribe(String topicName, Subscriber subscriber) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("Topic does not exist: " + topicName);
        topic.subscribe(subscriber);
    }

    public void unsubscribe(String topicName, Subscriber subscriber) {
        Topic topic = topics.get(topicName);
        if (topic != null) {
            topic.unsubscribe(subscriber);
        }
    }

    public void resetOffset(String topicName, Subscriber subscriber, long offset) {
        Topic topic = topics.get(topicName);
        if (topic == null) throw new IllegalArgumentException("Topic does not exist: " + topicName);
        topic.resetOffset(subscriber, offset);
    }

    public void shutdown() {
        for (Topic topic : topics.values()) {
            topic.shutdown();
        }
    }
}
