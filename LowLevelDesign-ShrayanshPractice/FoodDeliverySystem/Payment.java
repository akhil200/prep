public class Payment{
    private int id;
    private Order order;
    private int amount;
    private PaymentStatus status;
    private Date time;
    private PaymentMethod paymentMethod;
// contructor

    boolean pay(int amount){
        status = "STARTED";
        if(paymentMethod.pay(amount)){
            status="COMPLETED";
            return true;
        }
        else{
            status="FAILED";
            return false;
        }
    }
}