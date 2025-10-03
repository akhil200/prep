import java.util.NoSuchElementException;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Objects;

public class HashMap<K, V> implements Iterable<HashMap.Entry<K, V>> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private LinkedList<Entry<K, V>>[] buckets;
    private int capacity;
    private int size;
    private final float loadFactor;
    private int threshold;
    private int modCount = 0; // for fail-fast iterator

    @SuppressWarnings("unchecked")
    public HashMap() {
        this.capacity = DEFAULT_CAPACITY;
        this.loadFactor = DEFAULT_LOAD_FACTOR;
        this.threshold = (int) (capacity * loadFactor);
        buckets = new LinkedList[capacity];
    }

    // Hash function to calculate bucket index
    private int getBucketIndex(K key) {
        return (key == null) ? 0 : Math.abs(key.hashCode()) % capacity;
    }

    public V put(K key, V value) {
        int bucketIndex = getBucketIndex(key);
        if (buckets[bucketIndex] == null) {
            buckets[bucketIndex] = new LinkedList<>();
        }

        // Check if key exists, update value
        for (Entry<K, V> entry : buckets[bucketIndex]) {
            if (Objects.equals(entry.key, key)) {
                V oldValue = entry.value;
                entry.value = value;
                return oldValue;
            }
        }

        // Add new entry
        buckets[bucketIndex].add(new Entry<>(key, value));
        size++;
        modCount++;

        if (size > threshold) {
            resize();
        }
        return null;
    }

    public V get(K key) {
        int bucketIndex = getBucketIndex(key);
        if (buckets[bucketIndex] == null) return null;

        for (Entry<K, V> entry : buckets[bucketIndex]) {
            if (Objects.equals(entry.key, key)) {
                return entry.value;
            }
        }
        return null;
    }

    public V remove(K key) {
        int bucketIndex = getBucketIndex(key);
        if (buckets[bucketIndex] == null) return null;

        Iterator<Entry<K, V>> iterator = buckets[bucketIndex].iterator();
        while (iterator.hasNext()) {
            Entry<K, V> entry = iterator.next();
            if (Objects.equals(entry.key, key)) {
                V value = entry.value;
                iterator.remove();
                size--;
                modCount++;
                return value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        capacity *= 2;
        threshold = (int) (capacity * loadFactor);
        LinkedList<Entry<K, V>>[] oldBuckets = buckets;
        buckets = new LinkedList[capacity];
        size = 0;

        for (LinkedList<Entry<K, V>> bucket : oldBuckets) {
            if (bucket != null) {
                for (Entry<K, V> entry : bucket) {
                    put(entry.key, entry.value);
                }
            }
        }
    }

    // Iterator for the entries in the hashmap
    public Iterator<Entry<K, V>> iterator() {
        return new HashMapIterator();
    }

    // Entry class for key-value pair
    public static class Entry<K, V> {
        private final K key;
        private V value;

        public Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() { return key; }
        public V getValue() { return value; }
        public void setValue(V value) { this.value = value; }
    }

    // Internal linked list implementation
    private static class LinkedList<T> implements Iterable<T> {
        private Node<T> head;

        private static class Node<T> {
            T data;
            Node<T> next;
            Node(T data) { this.data = data; }
        }

        public void add(T element) {
            Node<T> node = new Node<>(element);
            node.next = head;
            head = node;
        }

        public Iterator<T> iterator() {
            return new Iterator<>() {
                private Node<T> current = head;
                private Node<T> prev = null;
                private Node<T> prevPrev = null;
                private boolean canRemove = false;

                public boolean hasNext() { return current != null; }

                public T next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    T data = current.data;
                    prevPrev = prev;
                    prev = current;
                    current = current.next;
                    canRemove = true;
                    return data;
                }

                public void remove() {
                    if (!canRemove) throw new IllegalStateException("next() not called or already removed");
                    if (prev == head) {
                        head = current;
                    } else {
                        prevPrev.next = current;
                    }
                    prev = null;
                    canRemove = false;
                }
            };
        }
    }

    // Iterator over all entries in HashMap
    private class HashMapIterator implements Iterator<Entry<K, V>> {
        private int bucketIndex = 0;
        private Iterator<Entry<K, V>> bucketIterator;
        private int expectedModCount = modCount;

        public boolean hasNext() {
            checkForComodification();
            if (bucketIterator != null && bucketIterator.hasNext()) return true;

            while (bucketIndex < capacity) {
                if (buckets[bucketIndex] != null) {
                    bucketIterator = buckets[bucketIndex].iterator();
                    if (bucketIterator.hasNext()) return true;
                }
                bucketIndex++;
            }
            return false;
        }

        public Entry<K, V> next() {
            checkForComodification();
            if (!hasNext()) throw new NoSuchElementException();
            return bucketIterator.next();
        }

        final void checkForComodification() {
            if (modCount != expectedModCount)
                throw new ConcurrentModificationException();
        }
    }
}
