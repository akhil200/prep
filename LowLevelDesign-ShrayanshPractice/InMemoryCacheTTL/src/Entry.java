package src;

public class Entry {
    private final String key;
    private Object value;
    private Long expiryTime; // Epoch ms, nullable

    public Entry(String key, Object value, Long expiryTime) {
        this.key = key;
        this.value = value;
        this.expiryTime = expiryTime;
    }

    public boolean isExpired(long now) {
        return expiryTime != null && now >= expiryTime;
    }

    public Object getValue() {
        return value;
    }

    public void setExpiryTime(Long expiryTime) {
        this.expiryTime = expiryTime;
    }
}

