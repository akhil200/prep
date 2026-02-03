import java.util.concurrent.atomic.AtomicInteger;

public class TopicSubscriber {
    private final AtomicInteger offset;
    private final String subscriberId;

    public TopicSubscriber(String subscriberId) {
        this.subscriberId = subscriberId;
        this.offset = new AtomicInteger(0);
    }

    public AtomicInteger getOffset() {
        return offset;
    }

    public String getSubscriberId() {
        return subscriberId;
    }
}
