public class ConsumerClient {
    private final Broker broker;
    private final String topicName;
    private final int partitionIndex;

    public ConsumerClient(Broker broker, String topicName, int partitionIndex) {
        this.broker = broker;
        this.topicName = topicName;
        this.partitionIndex = partitionIndex;
    }

    public Message poll() throws InterruptedException {
        Topic topic = broker.getTopic(topicName);
        Partition partition = topic.getPartitions().get(partitionIndex);
        return partition.dequeue();  // blocking
    }

    public void ack(Message message) {
        Partition partition = broker.getTopic(topicName).getPartitions().get(partitionIndex);
        partition.ack(message.getId());
    }

    public void nack(Message message) {
        Partition partition = broker.getTopic(topicName).getPartitions().get(partitionIndex);
        partition.nack(message.getId());
    }
}
