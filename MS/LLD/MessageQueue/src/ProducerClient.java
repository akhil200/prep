import java.util.UUID;

public class ProducerClient {
    private final Broker broker;

    public ProducerClient(Broker broker) {
        this.broker = broker;
    }

    public void send(String topicName, String key, String payload) {
        Topic topic = broker.getTopic(topicName);
        Partition partition = topic.getPartitionForKey(key);

        Message message = new Message(
                UUID.randomUUID().toString(),
                payload,
                System.currentTimeMillis()
        );

        partition.enqueue(message);
    }
}
