import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Broker {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public synchronized void createTopic(String name, int partitionCount) {
        if (topics.containsKey(name)) {
            throw new IllegalArgumentException("Topic already exists");
        }
        topics.put(name, new Topic(name, partitionCount));
    }

    public Topic getTopic(String name) {
        Topic topic = topics.get(name);
        if (topic == null) {
            throw new IllegalArgumentException("Topic not found: " + name);
        }
        return topic;
    }
}
