public class Main {
    public static void main(String[] args) throws InterruptedException {
        Broker broker = new Broker();

        // Create topic
        Topic ordersTopic = broker.createTopic("orders");

        // Subscribe
        broker.subscribe(ordersTopic, "sub1");
        broker.subscribe(ordersTopic, "sub2");

        // Publish messages
        broker.publish(ordersTopic, "Order-1 placed");
        broker.publish(ordersTopic, "Order-2 placed");
        broker.publish(ordersTopic, "Order-3 placed");

        // Wait for consumption
        Thread.sleep(1000);

        // Reset offset for sub1 to replay
        System.out.println("\n--- Resetting sub1 offset to 0 ---\n");
        broker.resetOffset(ordersTopic, "sub1", 0);

        Thread.sleep(1000);
    }
}
