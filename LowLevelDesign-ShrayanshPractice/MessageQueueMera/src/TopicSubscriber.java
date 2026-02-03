import java.util.concurrent.atomic.AtomicInteger;

public class TopicSubscriber {
    private final String id;
    private final AtomicInteger offset;

    public TopicSubscriber(String id) {
        this.id = id;
        this.offset = new AtomicInteger(0);
    }

    public String getId() {
        return id;
    }

    public AtomicInteger getOffset() {
        return offset;
    }

    public void consume(Message message) {
        System.out.println("Subscriber [" + id + "] consumed: " + message.getContent());
    }
}
