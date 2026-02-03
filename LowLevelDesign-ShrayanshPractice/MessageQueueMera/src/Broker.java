import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Broker {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public Topic createTopic(String topicName) {
        String topicId = UUID.randomUUID().toString();
        Topic topic = new Topic(topicId, topicName);
        topics.put(topicId, topic);
        return topic;
    }

    public void subscribe(Topic topic, String subscriberId) {
        TopicSubscriber topicSubscriber = new TopicSubscriber(subscriberId);
        topic.addSubscriber(topicSubscriber);

        // Start worker thread
        SubscriberWorker worker = new SubscriberWorker(topic, topicSubscriber);
        new Thread(worker).start();
    }

    public void publish(Topic topic, String content) {
        Message message = new Message(content);
        topic.addMessage(message);

        // Notify all subscribers
        for (TopicSubscriber ts : topic.getSubscribers()) {
            synchronized (ts) {
                ts.notify();
            }
        }
    }

    public void resetOffset(Topic topic, String subscriberId, int newOffset) {
        for (TopicSubscriber ts : topic.getSubscribers()) {
            if (ts.getId().equals(subscriberId)) {
                ts.getOffset().set(newOffset);
                synchronized (ts) {
                    ts.notify();
                }
                break;
            }
        }
    }
}
