import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

// Cache Interface
interface Cache<K, V> {
    V get(K key);
    void put(K key, V value);
    void remove(K key);
    void clear();
    int size();
}

// Cache Entry with TTL support
class CacheEntry<V> {
    private final V value;
    private final long creationTime;
    private final long ttlMillis; // Time to live in milliseconds

    public CacheEntry(V value, long ttlMillis) {
        this.value = value;
        this.ttlMillis = ttlMillis;
        this.creationTime = System.currentTimeMillis();
    }

    public boolean isExpired() {
        return ttlMillis > 0 && (System.currentTimeMillis() - creationTime) > ttlMillis;
    }

    public V getValue() {
        return value;
    }
}

// Eviction Policy Interface
interface EvictionPolicy<K> {
    void keyAccessed(K key);
    void keyAdded(K key);
    K evictKey();
    void keyRemoved(K key);
}

// LRU Eviction Policy Implementation
class LRUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final LinkedHashSet<K> accessOrder;

    public LRUEvictionPolicy() {
        this.accessOrder = new LinkedHashSet<>();
    }

    @Override
    public void keyAccessed(K key) {
        accessOrder.remove(key);
        accessOrder.add(key);
    }

    @Override
    public void keyAdded(K key) {
        accessOrder.add(key);
    }

    @Override
    public K evictKey() {
        Iterator<K> it = accessOrder.iterator();
        if (it.hasNext()) {
            K oldest = it.next();
            it.remove();
            return oldest;
        }
        return null;
    }

    @Override
    public void keyRemoved(K key) {
        accessOrder.remove(key);
    }
}

// Abstract Cache - base class
abstract class AbstractCache<K, V> implements Cache<K, V> {
    protected final int capacity;
    protected final Map<K, CacheEntry<V>> cacheMap;
    protected final EvictionPolicy<K> evictionPolicy;

    public AbstractCache(int capacity, EvictionPolicy<K> evictionPolicy) {
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        this.cacheMap = new HashMap<>();
    }

    @Override
    public int size() {
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.clear();
        // Assume evictionPolicy resets as well
    }

    @Override
    public void remove(K key) {
        cacheMap.remove(key);
        evictionPolicy.keyRemoved(key);
    }
}

// TTL Cache with put method supporting TTL and eviction
class TTLCache<K, V> extends AbstractCache<K, V> {

    public TTLCache(int capacity, EvictionPolicy<K> evictionPolicy) {
        super(capacity, evictionPolicy);
    }

    // Default put with no TTL - infinite TTL (0 means no expiry)
    @Override
    public void put(K key, V value) {
        put(key, value, 0);
    }

    // Put with TTL
    public synchronized void put(K key, V value, long ttlMillis) {
        if (cacheMap.containsKey(key)) {
            evictionPolicy.keyAccessed(key);
        } else {
            if (cacheMap.size() >= capacity) {
                K evictKey = evictionPolicy.evictKey();
                if (evictKey != null) {
                    cacheMap.remove(evictKey);
                }
            }
            evictionPolicy.keyAdded(key);
        }
        cacheMap.put(key, new CacheEntry<>(value, ttlMillis));
    }

    @Override
    public synchronized V get(K key) {
        CacheEntry<V> entry = cacheMap.get(key);
        if (entry == null) return null;
        if (entry.isExpired()) {
            cacheMap.remove(key);
            evictionPolicy.keyRemoved(key);
            return null;
        }
        evictionPolicy.keyAccessed(key);
        return entry.getValue();
    }
}

// Thread-safe Cache Decorator (using synchronized keyword)
class ThreadSafeCache<K, V> implements Cache<K, V> {
    private final Cache<K, V> delegateCache;

    public ThreadSafeCache(Cache<K, V> cache) {
        this.delegateCache = cache;
    }

    @Override
    public synchronized V get(K key) {
        return delegateCache.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        delegateCache.put(key, value);
    }

    @Override
    public synchronized void remove(K key) {
        delegateCache.remove(key);
    }

    @Override
    public synchronized void clear() {
        delegateCache.clear();
    }

    @Override
    public synchronized int size() {
        return delegateCache.size();
    }
}

// Usage Example
public class CacheDemo {
    public static void main(String[] args) throws InterruptedException {
        EvictionPolicy<String> lruPolicy = new LRUEvictionPolicy<>();
        Cache<String, String> cache = new TTLCache<>(3, lruPolicy);
        Cache<String, String> threadSafeCache = new ThreadSafeCache<>(cache);

        threadSafeCache.put("key1", "value1", 3000); // TTL 3 seconds
        threadSafeCache.put("key2", "value2");
        threadSafeCache.put("key3", "value3");

        System.out.println("Initial cache size: " + threadSafeCache.size());
        System.out.println("Get key1: " + threadSafeCache.get("key1")); // value1

        Thread.sleep(3500); // Wait for TTL expiry

        System.out.println("Get key1 after TTL expiry: " + threadSafeCache.get("key1")); // null

        threadSafeCache.put("key4", "value4"); // triggers eviction since capacity is 3

        System.out.println("Cache size after adding key4: " + threadSafeCache.size());
        System.out.println("Get key2: " + threadSafeCache.get("key2")); // value2 or null if evicted
        System.out.println("Get key3: " + threadSafeCache.get("key3")); // value3 or null if evicted
        System.out.println("Get key4: " + threadSafeCache.get("key4")); // value4
    }
}
