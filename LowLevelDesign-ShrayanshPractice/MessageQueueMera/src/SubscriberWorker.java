public class SubscriberWorker implements Runnable {
    private final Topic topic;
    private final TopicSubscriber topicSubscriber;

    public SubscriberWorker(Topic topic, TopicSubscriber topicSubscriber) {
        this.topic = topic;
        this.topicSubscriber = topicSubscriber;
    }

    @Override
    public void run() {
        while (true) {
            int currentOffset = topicSubscriber.getOffset().get();

            // Wait if no new messages
            while (currentOffset >= topic.getMessages().size()) {
                synchronized (topicSubscriber) {
                    try {
                        topicSubscriber.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                currentOffset = topicSubscriber.getOffset().get();
            }

            // Consume message
            Message message = topic.getMessages().get(currentOffset);
            topicSubscriber.consume(message);

            // Increment offset using CAS
            topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
        }
    }
}
