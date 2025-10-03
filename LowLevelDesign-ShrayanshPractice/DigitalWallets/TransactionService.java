class TransactionService {
    TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public Transaction createTransaction(String sourceUserId, String targetUserId, double amount, TransactionType type, PaymentMethod method, String merchantId) {
        Transaction txn = new Transaction();
        txn.transactionId = UUID.randomUUID().toString();
        txn.amount = amount;
        txn.type = type;
        txn.status = TransactionStatus.PENDING;
        txn.sourceUserId = sourceUserId;
        txn.targetUserId = targetUserId;
        txn.timestamp = new Date();
        txn.paymentMethod = method;
        txn.merchantId = merchantId;

        repo.save(txn);
        return txn;
    }
}
