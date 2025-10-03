import java.io.OutputStreamWriter;
import java.util.Set;

public class ExpenseManagementSystem {
    ExpenseDTO expenseDTO;
    ExpenseService expenseService;
    OweService oweService;
    public ExpenseManagementSystem(){
        expenseDTO = new ExpenseDTO();
        expenseService=new ExpenseService(expenseDTO);
        oweService=new OweService(expenseDTO);
    }
    public Expense addExpense(String paidBy, int amount, String splitStrategy, Set<String> participants){
        return expenseService.addExpense(paidBy,amount,splitStrategy,participants);
    }



}
