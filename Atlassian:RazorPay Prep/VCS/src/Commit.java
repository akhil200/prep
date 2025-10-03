import java.util.*;

public class Commit {
    private String id;
    private String message;
    private Map<String, String> changes; // Map of file path to content
    private long timestamp;

    public Commit(String id, String message, Map<String, String> changes) {
        this.id = id;
        this.message = message;
        this.changes = new HashMap<>(changes);
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getChanges() {
        return changes;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
