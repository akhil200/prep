import java.util.*;

public class Index {
    private final String field;
    private final Map<Object, Set<Integer>> indexMap = new HashMap<>();

    public Index(String field) {
        this.field = field;
    }

    public void add(Object value, int docId) {
        indexMap.computeIfAbsent(value, k -> new HashSet<>()).add(docId);
    }

    public void remove(Object value, int docId) {
        Set<Integer> set = indexMap.get(value);
        if (set != null) {
            set.remove(docId);
            if (set.isEmpty()) indexMap.remove(value);
        }
    }

    public Set<Integer> get(Object value) {
        return indexMap.getOrDefault(value, Collections.emptySet());
    }

    public String getField() {
        return field;
    }
}