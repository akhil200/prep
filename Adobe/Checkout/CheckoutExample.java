import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * To run:
 *   javac CheckoutExample.java
 *   java CheckoutExample
 */
public class CheckoutExample {

    // ========== ENUMS & VALUE TYPES ==========

    enum Role {
        CUSTOMER, ADMIN
    }

    enum CartStatus {
        ACTIVE, CHECKED_OUT
    }

    enum OrderStatus {
        CREATED, PAID, FAILED
    }

    enum PaymentStatus {
        PENDING, SUCCESS, FAILED
    }

    enum PaymentMethod {
        CARD, UPI
    }

    // ========== DOMAIN ENTITIES ==========

    static class User {
        Long id;
        String name;
        String email;
        Role role;

        public User(Long id, String name, String email, Role role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    static class Product {
        Long id;
        String name;
        double price;
        int stockQty;

        public Product(Long id, String name, double price, int stockQty) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stockQty = stockQty;
        }
    }

    static class CartItem {
        Long id;
        Long productId;
        int quantity;
        double unitPrice;

        public CartItem(Long id, Long productId, int quantity, double unitPrice) {
            this.id = id;
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public double lineTotal() {
            return unitPrice * quantity;
        }
    }

    static class Cart {
        Long id;
        Long userId;
        CartStatus status = CartStatus.ACTIVE;
        List<CartItem> items = new ArrayList<>();

        public Cart(Long id, Long userId) {
            this.id = id;
            this.userId = userId;
        }
    }

    static class OrderItem {
        Long id;
        Long productId;
        int quantity;
        double unitPrice;
        double lineTotal;
    }

    static class Order {
        Long id;
        Long userId;
        List<OrderItem> items = new ArrayList<>();
        double totalAmount;
        OrderStatus status;
    }

    static class Payment {
        Long id;
        Long orderId;
        double amount;
        PaymentMethod method;
        PaymentStatus status;
        String transactionRef;
    }

    // ========== AUTH / SECURITY ==========

    interface AuthService {
        User authenticate(String token);
    }

    static class DummyAuthService implements AuthService {
        // For simplicity, always return the same user
        @Override
        public User authenticate(String token) {
            return new User(1L, "Akhil", "akhil@example.com", Role.CUSTOMER);
        }
    }

    // ========== REPOSITORIES (IN-MEMORY) ==========

    interface ProductRepository {
        Product findById(Long id);
        void save(Product product);
        Collection<Product> findAll();
    }

    static class InMemoryProductRepository implements ProductRepository {
        private final Map<Long, Product> store = new HashMap<>();

        @Override
        public Product findById(Long id) {
            return store.get(id);
        }

        @Override
        public void save(Product product) {
            store.put(product.id, product);
        }

        @Override
        public Collection<Product> findAll() {
            return store.values();
        }
    }

    interface CartRepository {
        Cart findByUserId(Long userId);
        void save(Cart cart);
    }

    static class InMemoryCartRepository implements CartRepository {
        private final Map<Long, Cart> store = new HashMap<>();
        private final AtomicLong idGen = new AtomicLong(1);

        @Override
        public Cart findByUserId(Long userId) {
            return store.get(userId);
        }

        @Override
        public void save(Cart cart) {
            if (cart.id == null) {
                cart.id = idGen.getAndIncrement();
            }
            store.put(cart.userId, cart);
        }
    }

    interface OrderRepository {
        void save(Order order);
        Order findById(Long id);
    }

    static class InMemoryOrderRepository implements OrderRepository {
        private final Map<Long, Order> store = new HashMap<>();
        private final AtomicLong idGen = new AtomicLong(1);

        @Override
        public void save(Order order) {
            if (order.id == null) {
                order.id = idGen.getAndIncrement();
            }
            store.put(order.id, order);
        }

        @Override
        public Order findById(Long id) {
            return store.get(id);
        }
    }

    interface PaymentRepository {
        void save(Payment payment);
        Payment findById(Long id);
    }

    static class InMemoryPaymentRepository implements PaymentRepository {
        private final Map<Long, Payment> store = new HashMap<>();
        private final AtomicLong idGen = new AtomicLong(1);

        @Override
        public void save(Payment payment) {
            if (payment.id == null) {
                payment.id = idGen.getAndIncrement();
            }
            store.put(payment.id, payment);
        }

        @Override
        public Payment findById(Long id) {
            return store.get(id);
        }
    }

    // ========== SERVICES ==========

    interface CartService {
        Cart getOrCreateCartForUser(User user);
        void addItem(User user, Long productId, int qty);
    }

    static class CartServiceImpl implements CartService {
        private final CartRepository cartRepo;
        private final ProductRepository productRepo;
        private final AtomicLong cartItemIdGen = new AtomicLong(1);

        CartServiceImpl(CartRepository cartRepo, ProductRepository productRepo) {
            this.cartRepo = cartRepo;
            this.productRepo = productRepo;
        }

        @Override
        public Cart getOrCreateCartForUser(User user) {
            Cart cart = cartRepo.findByUserId(user.id);
            if (cart == null) {
                cart = new Cart(null, user.id);
                cartRepo.save(cart);
            }
            return cart;
        }

        @Override
        public void addItem(User user, Long productId, int qty) {
            Product product = productRepo.findById(productId);
            if (product == null) throw new RuntimeException("Product not found");
            if (qty <= 0) throw new RuntimeException("Quantity must be > 0");

            Cart cart = getOrCreateCartForUser(user);
            if (cart.status != CartStatus.ACTIVE) {
                throw new RuntimeException("Cart is not active");
            }

            CartItem item = new CartItem(
                    cartItemIdGen.getAndIncrement(),
                    productId,
                    qty,
                    product.price
            );
            cart.items.add(item);
            cartRepo.save(cart);
        }
    }

    interface PricingService {
        double calculateTotal(Cart cart);
    }

    static class SimplePricingService implements PricingService {
        @Override
        public double calculateTotal(Cart cart) {
            return cart.items.stream().mapToDouble(CartItem::lineTotal).sum();
        }
    }

    interface InventoryService {
        void checkAndReserve(Cart cart, ProductRepository productRepo);
    }

    static class SimpleInventoryService implements InventoryService {
        @Override
        public void checkAndReserve(Cart cart, ProductRepository productRepo) {
            // Very simple: just check stock and decrement.
            for (CartItem item : cart.items) {
                Product p = productRepo.findById(item.productId);
                if (p == null) throw new RuntimeException("Product not found: " + item.productId);
                if (p.stockQty < item.quantity) {
                    throw new RuntimeException("Not enough stock for product: " + p.name);
                }
            }
            // If all good, decrement
            for (CartItem item : cart.items) {
                Product p = productRepo.findById(item.productId);
                p.stockQty -= item.quantity;
                productRepo.save(p);
            }
        }
    }

    interface OrderService {
        Order createOrderFromCart(User user, Cart cart, double totalAmount);
        void markOrderPaid(Order order);
    }

    static class OrderServiceImpl implements OrderService {
        private final OrderRepository orderRepo;

        OrderServiceImpl(OrderRepository orderRepo) {
            this.orderRepo = orderRepo;
        }

        @Override
        public Order createOrderFromCart(User user, Cart cart, double totalAmount) {
            Order order = new Order();
            order.userId = user.id;
            order.status = OrderStatus.CREATED;
            order.totalAmount = totalAmount;

            long itemId = 1;
            for (CartItem ci : cart.items) {
                OrderItem oi = new OrderItem();
                oi.id = itemId++;
                oi.productId = ci.productId;
                oi.quantity = ci.quantity;
                oi.unitPrice = ci.unitPrice;
                oi.lineTotal = ci.lineTotal();
                order.items.add(oi);
            }

            orderRepo.save(order);

            // Mark cart as checked out
            cart.status = CartStatus.CHECKED_OUT;

            return order;
        }

        @Override
        public void markOrderPaid(Order order) {
            order.status = OrderStatus.PAID;
            orderRepo.save(order);
        }
    }

    // ========== PAYMENT STRATEGY ==========

    static class PaymentResult {
        boolean success;
        String transactionRef;
        String message;

        public static PaymentResult success(String ref) {
            PaymentResult r = new PaymentResult();
            r.success = true;
            r.transactionRef = ref;
            r.message = "OK";
            return r;
        }

        public static PaymentResult failure(String msg) {
            PaymentResult r = new PaymentResult();
            r.success = false;
            r.message = msg;
            return r;
        }
    }

    interface PaymentStrategy {
        PaymentResult pay(Order order);
    }

    static class CardPaymentStrategy implements PaymentStrategy {
        @Override
        public PaymentResult pay(Order order) {
            // Fake external call
            System.out.println("Processing CARD payment of " + order.totalAmount);
            return PaymentResult.success("CARD_TXN_" + order.id);
        }
    }

    static class UpiPaymentStrategy implements PaymentStrategy {
        @Override
        public PaymentResult pay(Order order) {
            // Fake external call
            System.out.println("Processing UPI payment of " + order.totalAmount);
            return PaymentResult.success("UPI_TXN_" + order.id);
        }
    }

    static class PaymentStrategyFactory {
        public static PaymentStrategy getStrategy(PaymentMethod method) {
            switch (method) {
                case CARD:
                    return new CardPaymentStrategy();
                case UPI:
                    return new UpiPaymentStrategy();
                default:
                    throw new IllegalArgumentException("Unsupported method: " + method);
            }
        }
    }

    interface PaymentService {
        Payment processPayment(Order order, PaymentMethod method);
    }

    static class PaymentServiceImpl implements PaymentService {
        private final PaymentRepository paymentRepo;

        PaymentServiceImpl(PaymentRepository paymentRepo) {
            this.paymentRepo = paymentRepo;
        }

        @Override
        public Payment processPayment(Order order, PaymentMethod method) {
            Payment payment = new Payment();
            payment.orderId = order.id;
            payment.amount = order.totalAmount;
            payment.method = method;
            payment.status = PaymentStatus.PENDING;
            paymentRepo.save(payment);

            PaymentStrategy strategy = PaymentStrategyFactory.getStrategy(method);
            PaymentResult result = strategy.pay(order);

            if (result.success) {
                payment.status = PaymentStatus.SUCCESS;
                payment.transactionRef = result.transactionRef;
                System.out.println("Payment success, ref = " + payment.transactionRef);
            } else {
                payment.status = PaymentStatus.FAILED;
                System.out.println("Payment failed: " + result.message);
            }
            paymentRepo.save(payment);
            return payment;
        }
    }

    interface NotificationService {
        void sendOrderConfirmation(Order order);
    }

    static class ConsoleNotificationService implements NotificationService {
        @Override
        public void sendOrderConfirmation(Order order) {
            System.out.println("Sending order confirmation for orderId: " + order.id);
        }
    }

    // ========== CHECKOUT FACADE ==========

    static class CheckoutRequest {
        PaymentMethod paymentMethod;
        public CheckoutRequest(PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
        }
    }

    static class CheckoutResponse {
        boolean success;
        String message;
        Long orderId;
    }

    static class CheckoutService {
        private final AuthService authService;
        private final CartService cartService;
        private final PricingService pricingService;
        private final InventoryService inventoryService;
        private final OrderService orderService;
        private final PaymentService paymentService;
        private final NotificationService notificationService;
        private final ProductRepository productRepo;

        CheckoutService(AuthService authService,
                        CartService cartService,
                        PricingService pricingService,
                        InventoryService inventoryService,
                        OrderService orderService,
                        PaymentService paymentService,
                        NotificationService notificationService,
                        ProductRepository productRepo) {
            this.authService = authService;
            this.cartService = cartService;
            this.pricingService = pricingService;
            this.inventoryService = inventoryService;
            this.orderService = orderService;
            this.paymentService = paymentService;
            this.notificationService = notificationService;
            this.productRepo = productRepo;
        }

        public CheckoutResponse checkout(String token, CheckoutRequest request) {
            CheckoutResponse resp = new CheckoutResponse();
            try {
                // 1. Auth
                User user = authService.authenticate(token);
                if (user == null) {
                    resp.success = false;
                    resp.message = "Unauthorized";
                    return resp;
                }

                // 2. Get cart
                Cart cart = cartService.getOrCreateCartForUser(user);
                if (cart.items.isEmpty()) {
                    resp.success = false;
                    resp.message = "Cart is empty";
                    return resp;
                }

                // 3. Pricing
                double total = pricingService.calculateTotal(cart);

                // 4. Inventory
                inventoryService.checkAndReserve(cart, productRepo);

                // 5. Order
                Order order = orderService.createOrderFromCart(user, cart, total);

                // 6. Payment
                Payment payment = paymentService.processPayment(order, request.paymentMethod);

                if (payment.status != PaymentStatus.SUCCESS) {
                    order.status = OrderStatus.FAILED;
                    resp.success = false;
                    resp.message = "Payment failed";
                    resp.orderId = order.id;
                    return resp;
                }

                // 7. Mark order paid
                orderService.markOrderPaid(order);

                // 8. Notify
                notificationService.sendOrderConfirmation(order);

                resp.success = true;
                resp.message = "Checkout successful";
                resp.orderId = order.id;
                return resp;

            } catch (Exception e) {
                resp.success = false;
                resp.message = "Error: " + e.getMessage();
                return resp;
            }
        }
    }

    // ========== MAIN (DEMO) ==========

    public static void main(String[] args) {
        // Setup repositories
        InMemoryProductRepository productRepo = new InMemoryProductRepository();
        InMemoryCartRepository cartRepo = new InMemoryCartRepository();
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        InMemoryPaymentRepository paymentRepo = new InMemoryPaymentRepository();

        // Seed some products
        productRepo.save(new Product(1L, "Laptop", 50000.0, 10));
        productRepo.save(new Product(2L, "Mouse", 500.0, 50));

        // Setup services
        AuthService authService = new DummyAuthService();
        CartService cartService = new CartServiceImpl(cartRepo, productRepo);
        PricingService pricingService = new SimplePricingService();
        InventoryService inventoryService = new SimpleInventoryService();
        OrderService orderService = new OrderServiceImpl(orderRepo);
        PaymentService paymentService = new PaymentServiceImpl(paymentRepo);
        NotificationService notificationService = new ConsoleNotificationService();

        CheckoutService checkoutService = new CheckoutService(
                authService,
                cartService,
                pricingService,
                inventoryService,
                orderService,
                paymentService,
                notificationService,
                productRepo
        );

        // Simulate user flow
        String token = "dummy-token";

        // Auth user and add items to cart
        User user = authService.authenticate(token);
        cartService.addItem(user, 1L, 1); // 1 laptop
        cartService.addItem(user, 2L, 2); // 2 mouse

        // Perform checkout
        CheckoutRequest req = new CheckoutRequest(PaymentMethod.CARD);
        CheckoutResponse resp = checkoutService.checkout(token, req);

        System.out.println("Checkout success: " + resp.success);
        System.out.println("Message: " + resp.message);
        System.out.println("Order ID: " + resp.orderId);
    }
}