import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.regex.*;
import java.lang.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        ExpenseManagementSystem expenseManagementSystem=new ExpenseManagementSystem();
        Set<String> participants = new HashSet<>();
        participants.add("B");
        participants.add("C");
        expenseManagementSystem.addExpense("A",200,"EQUAL",participants);
        participants.clear();
        participants.add("A");
        expenseManagementSystem.addExpense("B",300,"EQUAL",participants);
        Map<String,Integer> map = expenseManagementSystem.oweService.getBalance("A");
        Iterator<Map.Entry<String,Integer>> iterator= map.entrySet().iterator();
        for (Iterator<Map.Entry<String, Integer>> it = iterator; it.hasNext(); ) {
            Map.Entry<String, Integer> entry = it.next();
            System.out.println(entry.getKey()+" "+entry.getValue());
        }
        Map<String,Integer> map1 = expenseManagementSystem.oweService.getSimplifiedBalance("A");
        Iterator<Map.Entry<String,Integer>> iterator1= map1.entrySet().iterator();
        for (Iterator<Map.Entry<String, Integer>> it = iterator1; it.hasNext(); ) {
            Map.Entry<String, Integer> entry = it.next();
            System.out.println(entry.getKey()+" "+entry.getValue());
        }
//        expenseManagementSystem.getBalance();
//        expenseManagementSystem.getSimplifiedBalance();

    }
}