public class Payment{
    int amount;
    PaymentMethod method;
    public Payment(int amount, PaymentMethod method){
        this.amount = amount;
        this.method = method;
    }
    public void completePayment(){
        method.pay(amount);
        sop("Payment done");
    }
}