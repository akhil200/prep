import java.util.*;
import java.util.concurrent.*;

class NotificationBroker {
    private final ExecutorService executorService;

    public NotificationBroker(int threadCount) {
        // Asynchronous worker pool
        this.executorService = Executors.newFixedThreadPool(threadCount);
    }

    public void sendNotification(User user, String message, NotificationType type) {
        List<ChannelType> preferredChannels = user.getChannelsForType(type);

        if (preferredChannels.isEmpty()) {
            System.out.println("No preferences set for " + user.getUserId() + " for type " + type);
            return;
        }

        for (ChannelType channelType : preferredChannels) {
            // Task is submitted to the queue to be processed asynchronously
            executorService.submit(() -> {
                NotificationChannel channel = ChannelFactory.getChannel(channelType);
                if (channel != null) {
                    channel.send(user, message);
                }
            });
        }
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}
