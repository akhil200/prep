import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.regex.*;
import java.lang.*;


//he is going to subscribe.
  // compute cost for year month wise.
// year is flexibile to be chosen.
// jira - plan wise cost.
// input - customer id, product, tier, subscribing date.
// assumption - single customer.


// Plan - Type, cost.
// CostSystem - determine the cost as per the inputs.

// output - Map<String,int> costMap;



public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        CostSystem costSystem=new CostSystem();
        Date date = new Date("23/12/2025");
        Date trialStartdate= new Date("24/6/2025");
        Date trialEndDate= new Date("26/6/2025");
        int customerId=1;
        List<Integer> costs = costSystem.determineMonthlyCost(customerId,date,"STANDARD");
        for(int index=0;index<costs.size();index++) {
            System.out.println("Costs for customer id: "+customerId+ "is: " + costs.get(index));
        }
        System.out.println(costSystem.determineYearlyCost("STANDARD"));
        System.out.println(costSystem.determineYearlyCost("NORMAL"));
    }
}