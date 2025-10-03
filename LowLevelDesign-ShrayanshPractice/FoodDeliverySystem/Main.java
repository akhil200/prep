public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer();
        MenuItem burger = new MenuItem("1", "Burger", 200.0, true);
        CartItem item = new CartItem(burger, 2);

        customer.getCart().addItem(item);

        OrderService orderService = new OrderService();
        PaymentMethod method = new WalletPayment();

        try {
            String orderId = orderService.placeOrder(customer, customer.getCart().getItems(), method);
            System.out.println("Order confirmed: " + orderId);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
