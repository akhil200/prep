import java.util.*;

enum NotificationType {
    ORDER_UPDATE, PROMOTIONAL, SYSTEM_ALERT, FRIEND_REQUEST
}

enum ChannelType {
    EMAIL, SMS, PUSH
}

class User {
    private String userId;
    private String email;
    private String phoneNumber;
    // Maps a notification type to a list of preferred channels
    private Map<NotificationType, List<ChannelType>> preferences = new HashMap<>();

    public User(String userId, String email, String phoneNumber) {
        this.userId = userId;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public void addPreference(NotificationType type, List<ChannelType> channels) {
        preferences.put(type, channels);
    }

    public List<ChannelType> getChannelsForType(NotificationType type) {
        return preferences.getOrDefault(type, Collections.emptyList());
    }

    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
