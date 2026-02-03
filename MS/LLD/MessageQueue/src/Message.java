public class Message {
    private final String id;        // UUID
    private final String payload;   // JSON/String
    private final long timestamp;   // createdAt

    public Message(String id, String payload, long timestamp) {
        this.id = id;
        this.payload = payload;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
