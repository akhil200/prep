public class PrintSubscriber implements Subscriber {
    private final String name;

    public PrintSubscriber(String name) { this.name = name; }

    @Override
    public void onMessage(String topic, Message message) {
        System.out.printf("[%s] received on '%s': offset=%d, payload=%s%n", name, topic, message.getOffset(), message.getPayload());
    }

    @Override
    public String getName() { return name; }
}