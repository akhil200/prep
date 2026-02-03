package pullBased;

public interface Subscriber {
    void process(Message message, String topicName);
    String getName();
}

