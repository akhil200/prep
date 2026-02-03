public class PushBasedDemo {
    public static void main(String[] args) throws InterruptedException {
        MessageBrokerService broker = new MessageBrokerService();

        // Create topics
        broker.createTopic("sports");
        broker.createTopic("news");

        // Subscribers
        Subscriber alice = new PrintSubscriber("Alice");
        Subscriber bob = new PrintSubscriber("Bob");
        Subscriber charlie = new PrintSubscriber("Charlie");
        // Slow subscriber
        Subscriber slowSub = new Subscriber() {
            @Override
            public void onMessage(String topic, Message message) {
                try {
                    Thread.sleep(200); // Simulate delay
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.printf("[SLOW] %s received on '%s': offset=%d, payload=%s%n",
                        getName(), topic, message.getOffset(), message.getPayload());
            }
            @Override
            public String getName() { return "SlowSub"; }
        };

        // Subscribe Alice and Bob to sports
        broker.subscribe("sports", alice);
        broker.subscribe("sports", bob);

        // Subscribe Charlie and SlowSub to news
        broker.subscribe("news", charlie);
        broker.subscribe("news", slowSub);

        // Publish to sports
        broker.publish("sports", "Football match begins!");
        broker.publish("sports", "Goal scored!");
        broker.publish("sports", "Half-time update!");

        // Publish to news
        broker.publish("news", "Election scheduled!");
        broker.publish("news", "Rain in Mumbai!");

        // Test: New subscriber joining after some messages
        Subscriber dave = new PrintSubscriber("Dave");
        broker.subscribe("sports", dave); // Should only get new messages

        broker.publish("sports", "Second half starts!");

        // Test: Unsubscribe and ensure no more messages
        broker.unsubscribe("sports", bob);
        broker.publish("sports", "Player injured!");
        System.out.println("[Unsubscribe] Bob should not receive above message.");

        // Test: Replay for Alice from offset 1 (should get all but first message)
        System.out.println("\n[Replay] Alice replays sports from offset 1:");
        broker.resetOffset("sports", alice, 1);

        // Test: Unsubscribe and resubscribe (should get only new messages)
        broker.unsubscribe("sports", dave);
        broker.publish("sports", "Penalty kick!");
        broker.subscribe("sports", dave);
        broker.publish("sports", "Full-time whistle!");

        // Test: High-volume publishing
        System.out.println("\n[High volume publishing test]");
        for (int i = 0; i < 10; i++) {
            broker.publish("news", "Breaking news #" + i);
        }

        // Give time for async deliveries to complete
        Thread.sleep(2000);

        // Cleanup
        broker.shutdown();
    }
}
//What This Demonstrates
//
//Multiple topics and subscribers: Both sports and news topics, with subscribers on both.
//
//Late joiner: Dave subscribes to sports after initial messages; only gets new messages.
//
//Unsubscribe/resubscribe: Bob unsubscribes and stops getting messages. Dave resubscribes.
//
//Replay/reset offset: Alice replays all sports messages except the first.
//
//Slow consumer: SlowSub on news, simulates a slow subscriber.
//
//High volume publishing: Many messages published in rapid succession to stress test delivery.
//
//Async/parallel: All subscribers, including slow ones, receive messages in parallel.
//
//Graceful shutdown.