import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class EqualSplit implements SplitStrategy{

    @Override
    public void split(String paidBy, int amount, Set<String> participants, Map<String,Map<String,Integer>> oweMap) {
        if (participants == null || participants.isEmpty()) {
            return; // Avoid division by zero
        }
        int splitAmount = amount / participants.size();

        for (String participant : participants) {
            // A person doesn't owe themselves
            if (!participant.equals(paidBy)) {
                // Get the debt map for the person who owes
                Map<String, Integer> debts = oweMap.computeIfAbsent(participant, k -> new HashMap<>());
                // Add or update the amount they owe to the person who paid
                debts.merge(paidBy, splitAmount, Integer::sum); // Integer::sum is a clean way to write (a, b) -> a + b
            }
        }
    }
}
