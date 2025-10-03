import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Comparator;

public class OweService {
    ExpenseDTO expenseDTO;
    public OweService(ExpenseDTO expenseDTO){
        this.expenseDTO=expenseDTO;
    }
    //Map<String(Participant),Map<String,Integer>> oweMap;
    public Map<String,Integer> getBalance(String user){
        if (user == null || user.isEmpty()) {
            throw new UserNotFoundException("User cannot be null or empty");
        }
        if (!expenseDTO.oweMap.containsKey(user)) {
            throw new UserNotFoundException("User not found in the system");
        }
        if(expenseDTO.oweMap.containsKey(user)){
            return expenseDTO.oweMap.get(user);
        }
        else
            return null;
    }

    /**
     * Simplifies all debts in the system and returns the simplified debts for a specific user.
     * For example, if the final simplified state is that 'user' owes 'personA' $50,
     * this will return a map containing {"personA": 50}.
     *
     * @param user The user whose simplified debts are to be returned.
     * @return A map representing the minimal transactions the user needs to make.
     */
    public Map<String, Integer> getSimplifiedBalance(String user) {
        Map<String, Map<String, Integer>> simplifiedDebts = simplifyAllDebtsHeap();
        return simplifiedDebts.getOrDefault(user, new HashMap<>());
    }

    private synchronized Map<String, Map<String, Integer>> simplifyAllDebtsHeap() {
        // 1. Calculate net balance for every person
        Map<String, Integer> netBalances = new HashMap<>();
        for (Map.Entry<String, Map<String, Integer>> entry : expenseDTO.oweMap.entrySet()) {
            String personWhoOwes = entry.getKey();
            for (Map.Entry<String, Integer> debt : entry.getValue().entrySet()) {
                String personTheyOwe = debt.getKey();
                int amount = debt.getValue();

                netBalances.put(personWhoOwes, netBalances.getOrDefault(personWhoOwes, 0) - amount);
                netBalances.put(personTheyOwe, netBalances.getOrDefault(personTheyOwe, 0) + amount);
            }
        }

        // 2. Build heaps for creditors and debtors
        PriorityQueue<Map.Entry<String, Integer>> creditors = new PriorityQueue<>(
                (a, b) -> b.getValue() - a.getValue() // max-heap
        );
        PriorityQueue<Map.Entry<String, Integer>> debtors = new PriorityQueue<>(
                Comparator.comparingInt(Map.Entry::getValue) // min-heap (most negative first)
        );

        for (Map.Entry<String, Integer> entry : netBalances.entrySet()) {
            if (entry.getValue() > 0) {
                creditors.offer(new HashMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            } else if (entry.getValue() < 0) {
                debtors.offer(new HashMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            }
        }

        Map<String, Map<String, Integer>> simplifiedTransactions = new HashMap<>();

        // 3. Settle debts using heaps
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Map.Entry<String, Integer> creditor = creditors.poll();
            Map.Entry<String, Integer> debtor = debtors.poll();

            int settleAmount = Math.min(creditor.getValue(), -debtor.getValue());

            simplifiedTransactions
                    .computeIfAbsent(debtor.getKey(), k -> new HashMap<>())
                    .put(creditor.getKey(), settleAmount);

            int creditorLeft = creditor.getValue() - settleAmount;
            int debtorLeft = debtor.getValue() + settleAmount;

            if (creditorLeft > 0) {
                creditors.offer(new HashMap.SimpleEntry<>(creditor.getKey(), creditorLeft));
            }
            if (debtorLeft < 0) {
                debtors.offer(new HashMap.SimpleEntry<>(debtor.getKey(), debtorLeft));
            }
        }

        return simplifiedTransactions;
    }

    /**
     * Implements the debt simplification algorithm.
     * 1. Calculates the net balance for every person (total owed to them - total they owe).
     * 2. Uses a greedy approach to settle debts between people with negative balances (debtors)
     *    and positive balances (creditors).
     *
     * @return A map representing the simplified set of transactions for the entire system.
     *         Format: Map<PersonWhoOwes, Map<PersonTheyOwe, Amount>>
     */
    private Map<String, Map<String, Integer>> simplifyAllDebtsList() {
        // 1. Calculate the net balance for every person involved.
        Map<String, Integer> netBalances = new HashMap<>();
        // The DTO's oweMap is: Map<PersonWhoOwes, Map<PersonTheyOwe, Amount>>
        for (Map.Entry<String, Map<String, Integer>> entry : expenseDTO.oweMap.entrySet()) {
            String personWhoOwes = entry.getKey();
            for (Map.Entry<String, Integer> debt : entry.getValue().entrySet()) {
                String personTheyOwe = debt.getKey();
                int amount = debt.getValue();

                // Subtract from the person who owes
                netBalances.put(personWhoOwes, netBalances.getOrDefault(personWhoOwes, 0) - amount);
                // Add to the person who is owed
                netBalances.put(personTheyOwe, netBalances.getOrDefault(personTheyOwe, 0) + amount);
            }
        }
        // 2. Separate people into two lists: debtors (negative balance) and creditors (positive balance).
        List<Map.Entry<String, Integer>> debtors = new ArrayList<>();
        List<Map.Entry<String, Integer>> creditors = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : netBalances.entrySet()) {
            if (entry.getValue() < 0) {
                debtors.add(entry);
            } else if (entry.getValue() > 0) {
                creditors.add(entry);
            }
        }

        // 3. Greedily settle debts and record the simplified transactions.
        Map<String, Map<String, Integer>> simplifiedTransactions = new HashMap<>();
        int debtorIndex = 0;
        int creditorIndex = 0;

        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            Map.Entry<String, Integer> debtorEntry = debtors.get(debtorIndex);
            Map.Entry<String, Integer> creditorEntry = creditors.get(creditorIndex);

            String debtorName = debtorEntry.getKey();
            int debtorAmount = debtorEntry.getValue(); // e.g., -50

            String creditorName = creditorEntry.getKey();
            int creditorAmount = creditorEntry.getValue(); // e.g., 100

            // The amount to be settled is the smaller of the two absolute values.
            int settlementAmount = Math.min(Math.abs(debtorAmount), creditorAmount);

            // Record the transaction: debtor owes creditor the settlement amount.
            simplifiedTransactions
                    .computeIfAbsent(debtorName, k -> new HashMap<>())
                    .put(creditorName, settlementAmount);

            // Update balances in our temporary lists.
            debtorEntry.setValue(debtorAmount + settlementAmount);
            creditorEntry.setValue(creditorAmount - settlementAmount);

            // If a debtor's balance is now 0, move to the next debtor.
            if (debtorEntry.getValue() == 0) {
                debtorIndex++;
            }

            // If a creditor's balance is now 0, move to the next creditor.
            if (creditorEntry.getValue() == 0) {
                creditorIndex++;
            }
        }

        return simplifiedTransactions;
    }
}
