class CartItem {
    private MenuItem item;
    private int quantity;

    public double getTotalPrice() {
        return item.getPrice() * quantity;
    }

    // Constructor, Getters, Setters
}
