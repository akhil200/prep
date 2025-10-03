package src;

import java.util.Map;

// EvictionPolicy interface and TTLBasedEviction implementation remain the same
public interface EvictionPolicy {
    void evict(Map<String, Entry> entries, Clock clock);
}