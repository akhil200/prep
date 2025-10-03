class WalletService {
    WalletRepository walletRepo;
    TransactionService txnService;
    NotificationService notifyService;

    public WalletService(WalletRepository walletRepo, TransactionService txnService, NotificationService notifyService) {
        this.walletRepo = walletRepo;
        this.txnService = txnService;
        this.notifyService = notifyService;
    }

    public void createWallet(User user) {
        Wallet wallet = new Wallet(UUID.randomUUID().toString());
        user.wallet = wallet;
        walletRepo.save(wallet);
    }

    public boolean topUp(String userId, double amount, PaymentMethod method) {
        Wallet wallet = walletRepo.findByUserId(userId);
        if (wallet == null || wallet.status != WalletStatus.ACTIVE)
            throw new WalletNotFoundException("Invalid wallet.");

        if (!method.validate())
            throw new InvalidTransactionException("Invalid payment method.");

        Transaction txn = txnService.createTransaction(userId, null, amount, TransactionType.TOP_UP, method, null);
        wallet.balance += amount;
        txn.status = TransactionStatus.SUCCESS;
        wallet.transactions.add(txn);

        walletRepo.save(wallet);
        notifyService.send(userId, "Top-up successful: " + amount);
        return true;
    }

    public boolean transfer(String senderId, String receiverId, double amount) {
        Wallet sender = walletRepo.findByUserId(senderId);
        Wallet receiver = walletRepo.findByUserId(receiverId);

        if (sender == null || receiver == null)
            throw new WalletNotFoundException("Sender/Receiver wallet not found.");
        if (sender.balance < amount)
            throw new InsufficientBalanceException("Insufficient balance.");

        Transaction txn = txnService.createTransaction(senderId, receiverId, amount, TransactionType.TRANSFER, null, null);

        synchronized (this) {
            sender.balance -= amount;
            receiver.balance += amount;
        }

        txn.status = TransactionStatus.SUCCESS;
        sender.transactions.add(txn);
        receiver.transactions.add(txn);

        walletRepo.save(sender);
        walletRepo.save(receiver);

        notifyService.send(senderId, "Transferred " + amount + " to " + receiverId);
        notifyService.send(receiverId, "Received " + amount + " from " + senderId);
        return true;
    }

    public double checkBalance(String userId) {
        Wallet wallet = walletRepo.findByUserId(userId);
        if (wallet == null) throw new WalletNotFoundException("Wallet not found.");
        return wallet.balance;
    }
}

