import services.*;
import model.*;
import exception.*;
import payment.*;

public class Main {
    public static void main(String[] args) {
        try {
            // Initialize services
            UserService userService = new UserServiceImpl();
            WalletService walletService = new WalletServiceImpl();
            TransactionService transactionService = new TransactionServiceImpl(walletService);

            // Create users
            User alice = userService.createUser("Alice");
            User bob = userService.createUser("Bob");

            // Create wallets
            Wallet aliceWallet = walletService.createWallet(alice.getId());
            Wallet bobWallet = walletService.createWallet(bob.getId());

            // Top up Alice's wallet via UPI
            PaymentMethod upiPayment = new UPIPayment("alice@upi");
            walletService.topUp(alice.getId(), 1000.0, upiPayment);
            System.out.println("Topped up $1000 to Alice's wallet using UPI.");

            // Transfer funds from Alice to Bob
            transactionService.transferFunds(aliceWallet.getId(), bobWallet.getId(), 250.0);
            System.out.println("Transferred $250 from Alice to Bob.");

            // Show balances
            System.out.println("Alice's balance: $" + walletService.getBalance(aliceWallet.getId()));
            System.out.println("Bob's balance: $" + walletService.getBalance(bobWallet.getId()));

        } catch (UserNotFoundException | WalletNotFoundException | InsufficientFundsException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
