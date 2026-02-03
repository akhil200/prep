package pullBased;

public class PullBasedDemo {
    public static void main(String[] args) throws InterruptedException {
        MessageBrokerService broker = new MessageBrokerService();

        broker.createTopic("sports");
        broker.createTopic("news");

        Subscriber alice = new PrintSubscriber("Alice");
        Subscriber bob = new PrintSubscriber("Bob");

        broker.subscribe("sports", alice);
        broker.subscribe("sports", bob);

        // Publisher thread
        Thread publisher = new Thread(() -> {
            try {
                broker.publish("sports", "Football match begins!");
                Thread.sleep(100);
                broker.publish("sports", "Goal scored!");
                Thread.sleep(200);
                broker.publish("sports", "Half-time update!");
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        publisher.start();

        // Each subscriber polls in its own thread
        Runnable poller = () -> {
            Subscriber sub = Thread.currentThread().getName().equals("AliceThread") ? alice : bob;
            try {
                for (int i = 0; i < 4; i++) {
                    Message msg = broker.poll("sports", sub, 1000);
                    if (msg != null) sub.process(msg, "sports");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread aliceThread = new Thread(poller, "AliceThread");
        Thread bobThread = new Thread(poller, "BobThread");

        aliceThread.start();
        bobThread.start();

        publisher.join();
        aliceThread.join();
        bobThread.join();

        // Offset reset/replay for Alice
        System.out.println("\n[Replay] Alice replays sports from offset 1:");
        broker.resetOffset("sports", alice, 1L);
        for (int i = 0; i < 3; i++) {
            Message msg = broker.poll("sports", alice, 100);
            if (msg != null) alice.process(msg, "sports");
        }
    }
}
