public class PaymentService{
    Payment payment;
    doPayment(int amount,String method){
       // based on value of method, create and pass appropirate instance,
        payment=new Payment(amount,new Card());
        payment.completePayment();
    }
}