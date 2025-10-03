package src;

import java.util.Map;

public class TTLBasedEviction implements EvictionPolicy {
    @Override
    public void evict(Map<String, Entry> entries, Clock clock) {
        long now = clock.now();
        entries.entrySet().removeIf(e -> e.getValue().isExpired(now));
    }
}