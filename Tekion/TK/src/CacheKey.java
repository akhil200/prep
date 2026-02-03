import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class CacheKey {
    private final HashMap<String, ArrayList<String>> inputMap;
    private final ArrayList<String> inputArr;
    private final int n;

    public CacheKey(HashMap<String, ArrayList<String>> inputMap, ArrayList<String> inputArr, int n) {
        this.inputMap = new HashMap<>();
        for (java.util.Map.Entry<String, ArrayList<String>> entry : inputMap.entrySet()) {
            this.inputMap.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        this.inputArr = new ArrayList<>(inputArr);
        this.n = n;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CacheKey cacheKey = (CacheKey) o;
        return n == cacheKey.n &&
                inputMap.equals(cacheKey.inputMap) &&
                inputArr.equals(cacheKey.inputArr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inputMap, inputArr, n);
    }
}