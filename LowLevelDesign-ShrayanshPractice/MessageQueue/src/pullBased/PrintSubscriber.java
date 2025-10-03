package pullBased;

public class PrintSubscriber implements Subscriber {
    private final String name;
    public PrintSubscriber(String name) { this.name = name; }

    @Override
    public void process(Message message, String topicName) {
        System.out.printf("[%s] received on '%s': offset=%d, payload=%s%n",
                name, topicName, message.getOffset(), message.getPayload());
    }

    @Override
    public String getName() { return name; }
}
