public class Payment {
    PaymentMethod paymentMethod;

    public Payment(String method){
        switch(method){
            case "UPI":
                paymentMethod=new UPI();
        }
    }

    public boolean pay(){
        this.paymentMethod.pay();
        return true;
    }
}
