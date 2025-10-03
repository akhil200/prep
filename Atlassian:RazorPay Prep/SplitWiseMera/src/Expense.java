import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.regex.*;
import java.lang.*;

public class Expense {
    private int id;
    private int amount;
    private Set<String> participants;
    private String addedBy;
    private Date time;
    private String paidByUser;
    private String title;
    private String splitStrategy;

    public Expense(String paidBy,int amount,String splitStrategy,Set<String> participants){
        if (paidBy == null || paidBy.isEmpty()) {
            throw new InvalidExpenseException("PaidBy user cannot be null or empty");
        }
        if (amount <= 0) {
            throw new InvalidExpenseException("Amount must be positive");
        }
        if (participants == null || participants.isEmpty()) {
            throw new InvalidExpenseException("Participants cannot be null or empty");
        }
//        if (!participants.contains(paidBy)) {
//            throw new InvalidExpenseException("PaidBy user must be in participants list");
//        }
        this.splitStrategy=splitStrategy;
        this.paidByUser=paidBy;
        this.amount=amount;
        this.participants=participants;
    }

}
