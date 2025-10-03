import java.util.*;

public class ExpenseService {
    ExpenseDTO expenseDTO;
    private SplitStrategy splitStrategy;

    public ExpenseService(ExpenseDTO expenseDTO){
        this.expenseDTO=expenseDTO;
    }

    public Expense addExpense(String paidBy, int amount, String splitStrategy, Set<String> participants){
        Expense expense=new Expense(paidBy,amount,splitStrategy,participants);
        // Use computeIfAbsent to get the list for 'paidBy', or create a new one if it doesn't exist.
        expenseDTO.expenseMap.computeIfAbsent(paidBy, k -> new ArrayList<>()).add(expense);
        for(String participant:participants){
            expenseDTO.partOfExpenseMap.computeIfAbsent(participant, k -> new ArrayList<>()).add(expense);
        }
        this.split(paidBy,amount,participants,splitStrategy);
        return expense;
    }

    public void split(String paidBy, int amount, Set<String> participants,String splitStrategy){
        if(splitStrategy=="EQUAL")
            this.splitStrategy=new EqualSplit();
        this.splitStrategy.split(paidBy, amount, participants, this.expenseDTO.oweMap);
    }

    public List<Expense> getExpenseAddedby(String user) {
        return expenseDTO.expenseMap.get(user);
    }

    public List<Expense> getExpensePartOf(String user){
        return expenseDTO.partOfExpenseMap.get(user);
    }

}
