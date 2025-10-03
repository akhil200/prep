package src;

// IKeyValueStore interface (contract for the main store)
public interface IKeyValueStore {
    void set(String key, Object value, Long ttl);
    Object get(String key);
    void delete(String key);
    boolean exists(String key);
    int size();
    void clear();
    void updateTTL(String key, Long ttl);
    void clearExpiredEntries();
}