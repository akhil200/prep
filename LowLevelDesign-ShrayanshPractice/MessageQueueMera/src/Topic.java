import java.util.ArrayList;
import java.util.List;

public class Topic {
    private final String id;
    private final String name;
    private final List<Message> messages;
    private final List<TopicSubscriber> subscribers;

    public Topic(String id, String name) {
        this.id = id;
        this.name = name;
        this.messages = new ArrayList<>();
        this.subscribers = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public synchronized void addMessage(Message message) {
        messages.add(message);
    }

    public synchronized List<Message> getMessages() {
        return messages;
    }

    public synchronized void addSubscriber(TopicSubscriber subscriber) {
        subscribers.add(subscriber);
    }

    public synchronized List<TopicSubscriber> getSubscribers() {
        return subscribers;
    }
}
