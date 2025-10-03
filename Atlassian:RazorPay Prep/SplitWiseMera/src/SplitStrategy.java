import java.util.Map;
import java.util.Set;

public interface SplitStrategy {
    public void split(String paidBy, int amount, Set<String> participants, Map<String, Map<String,Integer>> oweMap);
}
