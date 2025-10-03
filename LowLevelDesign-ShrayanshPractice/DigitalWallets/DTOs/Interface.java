interface WalletRepository {
    Wallet findByUserId(String userId);
    void save(Wallet wallet);
}

interface TransactionRepository {
    void save(Transaction txn);
}
