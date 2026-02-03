import java.util.*;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize System
        NotificationBroker broker = new NotificationBroker(5);

        // 2. Setup User
        User user1 = new User("U001", "dev@example.com", "+123456789");
        user1.addPreference(NotificationType.ORDER_UPDATE, Arrays.asList(ChannelType.EMAIL, ChannelType.SMS));

        // 3. Trigger Notification
        System.out.println("Triggering notification...");
        broker.sendNotification(user1, "Your order #123 has been shipped!", NotificationType.ORDER_UPDATE);

        // Wait a bit for async tasks to complete
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Cleanup
        broker.shutdown();
        System.out.println("Done!");
    }
}
