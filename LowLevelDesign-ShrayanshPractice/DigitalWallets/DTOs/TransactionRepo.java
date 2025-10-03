class InMemoryTransactionRepository implements TransactionRepository {
    List<Transaction> txns = new ArrayList<>();

    public void save(Transaction txn) {
        txns.add(txn);
    }
}
