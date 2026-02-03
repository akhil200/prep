import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.*;
import java.lang.*;

public class ExpenseDTO {
//    Map<String(addedBy User),List<Expense>> expenseMap;
//    Map<String(user),List<ExpenseId>> partOfExpenseMap;
//    //Map<String(user),List<Pair<User,Amount>>> oweMap;
//    Map<String(Participant),Map<String,Integer>> oweMap;
    Map<String,List<Expense>> expenseMap;
    Map<String,List<Expense>> partOfExpenseMap;
    Map<String,Map<String,Integer>> oweMap;
    public ExpenseDTO(){
        expenseMap=new ConcurrentHashMap<>();
        partOfExpenseMap=new ConcurrentHashMap<>();
        oweMap=new ConcurrentHashMap<>();
    }
}
