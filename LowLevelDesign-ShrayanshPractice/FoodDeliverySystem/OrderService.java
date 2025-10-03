import java.util.UUID;

class OrderService {
    private PaymentService paymentService = new PaymentService();
    private DeliveryService deliveryService = new DeliveryService();
    private RestaurantService restaurantService = new RestaurantService();
    public synchronized String placeOrder(Customer customer, List<CartItem> items, PaymentMethod method) {
        double total = customer.getCart().getTotalAmount();
        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId,items,customer);
        System.out.println("Order placed: " + orderId);
        boolean paymentSuccess = paymentService.processPayment(order,total, method);
        if (!paymentSuccess) throw new RuntimeException("Payment failed");
        // NOTIFY restraunt and check if order is confirmed??
        orderRepository.save(order);
        // Notify restaurant
        order.setStatus(restaurantService.notifyRestaurant(order));
        if(status="REJECTED_BY_RESTAURANT")
            throw new RuntimeException("Restaurant rejected the order");
        String eta=computeEta();
        deliveryService.initiateDelivery(order,eta);
        return  orderId;
    }
}
