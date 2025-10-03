class PaymentService {
    private final Map<String, Payment> payments = new HashMap<>();
    private static final int MAX_RETRIES = 3;
    private static final int BASE_DELAY_MS = 1000; // 1 second
    private static final Random random = new Random();

    public boolean processPayment(double amount, PaymentMethod method) {
       // Ideally, the paymentId would be created before calling this and passed in or associated with the order in OrderService
        // For this example, we generate it here for simplicity
        String paymentId = getOrCreatePaymentIdForOrder(order);
        Payment payment = payments.get(paymentId);
        try{
            if (payment != null && payment.getStatus() == PaymentStatus.COMPLETED) {
                System.out.println("Payment for order " + order.getId() + " already completed (idempotency), returning success.");
                return true; // Already succeeded, return success
            }
            if (payment == null) { //New payment
                payment = new Payment(paymentId, order, amount, method);
                payments.put(paymentId, payment);
            }
            if (payment.getStatus() == PaymentStatus.INPROGRESS) {
                System.out.println("Payment for order " + order.getId() + " is already in progress (idempotency), will retry");
            }
            if (payment.getStatus() == PaymentStatus.FAILED || payment.getStatus() == PaymentStatus.INITIATED || payment.getStatus() == PaymentStatus.INPROGRESS) {
                for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                    boolean success = payment.pay(amount);  //The pay method should update the status inside the payment object
                    if (success) {
                        return true;
                    } else {
                        System.err.println("Payment failed for order " + order.getId() + ", attempt " + attempt + " of " + MAX_RETRIES + " PaymentId: " + paymentId);
                        if (attempt < MAX_RETRIES) {
                            long delay = calculateExponentialBackoff(attempt);
                            try {
                                Thread.sleep(delay);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        }
                    }
                }
            System.err.println("Payment failed for order " + order.getId() + " after " + MAX_RETRIES + " attempts. PaymentId: " + paymentId);
            throw new PaymentFailedException("Payment failed after " + MAX_RETRIES + " attempts");
            }
        } catch (PaymentMethodException e) {
            // Catch specific exception from payment method (if available)
            System.err.println("Payment method error: " + e.getMessage());
            throw new PaymentProcessingException("Error during payment method execution", e);
        }
    }

    public List<Payment> getPaymentHistory(String customerId) {
        // In production: query database to get payments for this customer
        //For now, we simulate with in-memory data
        List<Payment> history = new ArrayList<>();
        for (Payment payment : payments.values()) {
          //In production, you'd likely have a Customer ID associated with the payment
            if (payment.getOrder().getCustomer().getId().equals(customerId)) { 
                history.add(payment);
            }
        }
        return history;
    }

    public boolean refundPayment(String paymentId) throws PaymentProcessingException {
        // In production, you'd likely have more checks (e.g., order status, time limits for refunds)
        //and would interact with a payment gateway for the refund
        Payment payment = payments.get(paymentId);
        if (payment == null) {
            throw new PaymentNotFoundException("Payment not found: " + paymentId);
        }
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentRefundException("Cannot refund payment " + paymentId + " with status " + payment.getStatus());
        }
        System.out.println("Refunding payment: " + paymentId + ", amount: " + payment.getAmount());
        //  Assuming payment method handles refund and returns true/false for success
        try{
            boolean refundSuccess = payment.getPaymentMethod().refund(payment.getAmount());
             if (refundSuccess) {
                 payment.setStatus(PaymentStatus.REFUNDED); //Add REFUNDED status to enum
                  // In production: update payment status in database to REFUNDED
                 return true;
             } else {
            System.err.println("Refund failed for payment: " + paymentId);
                return false;
            }
        } catch (PaymentMethodException e){
            //Handle exceptions during refund processing.
            System.err.println("Error during refund for payment" + paymentId + ":" + e.getMessage());
            throw new PaymentRefundException("Error during refund: " + e.getMessage(), e);
        }

    
    private long calculateExponentialBackoff(int attempt) {
        double jitter = random.nextDouble() * BASE_DELAY_MS * 0.5;
        return delay + (long) jitter;
    }
    private String getOrCreatePaymentIdForOrder(Order order){
        //In a proper system you would store the payment ID with the order
        //and retrieve it here.
        //For now we just re-use the order ID
        //return order.getId();
        //and retrieve it from a database if it exists.
        //If it doesn't exist, you would generate a new one, store it with the order, and return it.
        //For now (in this in-memory example),  we check the payments map
        
        String existingId = payments.keySet().stream().filter(key -> payments.get(key).getOrder().getId().equals(order.getId())).findFirst().orElse(null);
        return existingId != null ? existingId : UUID.randomUUID().toString();

    }
}

class PaymentProcessingException extends Exception {
    public PaymentProcessingException(String message) { super(message);}
    public PaymentProcessingException(String message, Throwable cause) { super(message, cause);}
}

class PaymentFailedException extends PaymentProcessingException{
    public PaymentFailedException(String message) { super(message);}
}
class PaymentNotFoundException extends PaymentProcessingException {
  public PaymentNotFoundException(String message) { super(message); }
}
class PaymentRefundException extends PaymentProcessingException {
  public PaymentRefundException(String message) { super(message); }
  public PaymentRefundException(String message, Throwable cause) { super(message, cause); }
}
}