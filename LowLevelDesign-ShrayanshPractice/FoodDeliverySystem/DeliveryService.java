class DeliveryService {
    Delivery delivery;
    public void initiateDelivery(Order order,Date eta){
        delivery=new Delivery(order,eta,"WAITING_FOR_RESTRAUNT");
        assignDeliveryPartner(String orderId);

    }
    private void assignDeliveryPartner(String orderId) {
        System.out.println("Assigned delivery partner to order: " + orderId);
    }
}
