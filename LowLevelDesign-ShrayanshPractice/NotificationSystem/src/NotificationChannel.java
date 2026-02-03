import java.util.*;

interface NotificationChannel {
    void send(User user, String message);
}

class EmailChannel implements NotificationChannel {
    public void send(User user, String message) {
        System.out.println("Sending Email to " + user.getEmail() + ": " + message);
    }
}

class SMSChannel implements NotificationChannel {
    public void send(User user, String message) {
        System.out.println("Sending SMS to " + user.getPhoneNumber() + ": " + message);
    }
}

class PushChannel implements NotificationChannel {
    public void send(User user, String message) {
        System.out.println("Sending Push to " + user.getUserId() + ": " + message);
    }
}

// Factory to fetch the right channel implementation
class ChannelFactory {
    private static final Map<ChannelType, NotificationChannel> channels = new HashMap<>();

    static {
        channels.put(ChannelType.EMAIL, new EmailChannel());
        channels.put(ChannelType.SMS, new SMSChannel());
        channels.put(ChannelType.PUSH, new PushChannel());
    }

    public static NotificationChannel getChannel(ChannelType type) {
        return channels.get(type);
    }
}
