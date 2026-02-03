import javax.naming.InvalidNameException;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CostSystem {
    private int standardPlanCost;
    private int premiumPlanCost;
    private int defaultValue;
    public CostSystem(){
        standardPlanCost=100;
        premiumPlanCost=200;
        defaultValue=10;
    }

//    boolean isValid(Date date){
////        LocalDate currentDate
////                = LocalDate.parse(date);
////
////        // Get day from date
////        int day = currentDate.getDayOfMonth();
////
////        // Get month from date
////        Month month = currentDate.getMonth();
////
////        // Get year from date
////        int year = currentDate.getYear();
//
//        Calendar cal = Calendar.getInstance();
//        cal.setTime(date);
//        int month = cal.get(Calendar.MONTH);
//        int day=cal.get(Calendar.DATE);
//        if(month>12 || month<0)
//            return false;
//        if(day>31 || day<0)
//            return false;
//        return true;
//    }

    List<Integer> determineMonthlyCost(int customerid, Date subscribingDate,String tier){
//        if(!isValid(subscribingDate)){
//            System.out.println("Date is invalid");
//            return null;
//        }
        List<Integer> costList= new ArrayList<>();
        int cost=0;
        if(tier.equals("STANDARD")){
            cost=standardPlanCost;
        }
        else if(tier.equals("PREMIUM")){
            cost=premiumPlanCost;
        }
        else {
            cost=defaultValue;
        }
        for(int month=0;month<12;month++){
            costList.add(cost);
        }
        return costList;
    }

    int determineYearlyCost(String tier){
        int cost=0;
        if(tier.equals("STANDARD")){
            cost=standardPlanCost;
        }
        else if(tier.equals("PREMIUM")){
            cost=premiumPlanCost;
        }
        else {
            cost=defaultValue;
        }
        return cost*12;
    }
}
