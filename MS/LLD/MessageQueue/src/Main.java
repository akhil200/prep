public class Main {
    public static void main(String[] args) {
        Broker broker = new Broker();
        broker.createTopic("orders", 3);

        ProducerClient producer = new ProducerClient(broker);

        // start consumer for partition 0
        ConsumerClient consumer = new ConsumerClient(broker, "orders", 0);

        Thread consumerThread = new Thread(() -> {
            while (true) {
                try {
                    Message msg = consumer.poll();
                    System.out.println("Consumed: " + msg.getPayload());
                    // process message
                    consumer.ack(msg);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        consumerThread.start();

        // produce some messages
        for (int i = 0; i < 10; i++) {
            producer.send("orders", "user-" + (i % 3), "order-" + i);
        }
    }
}
