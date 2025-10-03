class InMemoryWalletRepository implements WalletRepository {
    Map<String, Wallet> store = new HashMap<>();

    public Wallet findByUserId(String userId) {
        return store.get(userId);
    }

    public void save(Wallet wallet) {
        store.put(wallet.walletId, wallet);
    }
}
