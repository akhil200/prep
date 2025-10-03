class WalletPayment implements PaymentMethod {
    @Override
    public boolean pay(double amount) {
        System.out.println("Paid using wallet: " + amount);
        return true;
    }
}
