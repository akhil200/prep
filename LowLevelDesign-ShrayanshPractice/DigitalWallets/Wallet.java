class Wallet {
    String walletId;
    double balance;
    WalletStatus status;
    List<Transaction> transactions = new ArrayList<>();

    public Wallet(String walletId) {
        this.walletId = walletId;
        this.balance = 0.0;
        this.status = WalletStatus.ACTIVE;
    }
}

