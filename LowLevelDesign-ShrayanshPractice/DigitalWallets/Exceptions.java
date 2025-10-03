class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException(String msg) { super(msg); }
}

class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String msg) { super(msg); }
}

class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String msg) { super(msg); }
}
