package src;

import java.util.concurrent.ConcurrentHashMap;

// InMemoryKeyValueStore class with input validation & logic
public class InMemoryKeyValueStore implements IKeyValueStore {
    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();
    private final EvictionPolicy evictionPolicy;
    private final Clock clock;

    public InMemoryKeyValueStore(EvictionPolicy evictionPolicy, Clock clock) {
        this.evictionPolicy = evictionPolicy;
        this.clock = clock;
    }

    @Override
    public void set(String key, Object value, Long ttl) {
        validateKey(key);
        validateTTL(ttl);

        Long expiry = (ttl == null) ? null : clock.now() + ttl;
        entries.put(key, new Entry(key, value, expiry));
    }

    @Override
    public Object get(String key) {
        validateKey(key);

        Entry entry = entries.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(clock.now())) {
            entries.remove(key);
            return null;
        }
        return entry.getValue();
    }

    @Override
    public void delete(String key) {
        validateKey(key);
        entries.remove(key);
    }

    @Override
    public boolean exists(String key) {
        validateKey(key);

        Entry entry = entries.get(key);
        if (entry == null || entry.isExpired(clock.now())) {
            entries.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public int size() {
        clearExpiredEntries();
        return entries.size();
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public void updateTTL(String key, Long ttl) {
        validateKey(key);
        validateTTL(ttl);

        Entry entry = entries.get(key);
        if (entry != null && !entry.isExpired(clock.now())) {
            Long expiry = (ttl == null) ? null : clock.now() + ttl;
            entry.setExpiryTime(expiry);
        }
    }

    @Override
    public void clearExpiredEntries() {
        evictionPolicy.evict(entries, clock);
    }

    // Validation helpers
    private void validateKey(String key) {
        if (key == null || key.isEmpty())
            throw new InvalidKeyException("Key must not be null or empty");
    }

    private void validateTTL(Long ttl) {
        if (ttl != null && ttl < 0)
            throw new InvalidTTLException("TTL must not be negative");
    }
}
