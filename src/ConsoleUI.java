import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final List<User> users;
    private final List<WalletAccount> wallets;
    private final PaymentProcessor paymentProcessor;
    private int nextUserNumber;
    private int nextPersonalWalletNumber;
    private int nextMerchantWalletNumber;

    public ConsoleUI() {
        scanner = new Scanner(System.in);
        users = new ArrayList<>();
        wallets = new ArrayList<>();
        paymentProcessor = new PaymentProcessor();
        nextUserNumber = 1;
        nextPersonalWalletNumber = 1;
        nextMerchantWalletNumber = 1;
    }

    public void start() {
        printTitle();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getNumberInput("Choose an option: ");

            switch (choice) {
                case -1:
                case 9:
                    running = false;
                    System.out.println("Thank you for using Digital Wallet System.");
                    System.out.println("Goodbye!");
                    break;
                case 1:
                    createUser();
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    createWallet();
                    break;
                case 4:
                    viewAllWallets();
                    break;
                case 5:
                    viewWalletDetails();
                    break;
                case 6:
                    depositMoney();
                    break;
                case 7:
                    withdrawMoney();
                    break;
                case 8:
                    transferMoney();
                    break;
                default:
                    System.out.println("Invalid menu option. Please try again.");
            }
        }
    }

    private void printTitle() {
        System.out.println("==================================================");
        System.out.println("          DIGITAL WALLET & PAYMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println("No users or wallets have been created yet.");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("================ MAIN MENU ================");
        System.out.println("1. Create User");
        System.out.println("2. View Users");
        System.out.println("3. Create Wallet for a User");
        System.out.println("4. View All Wallets");
        System.out.println("5. View Wallet Details");
        System.out.println("6. Deposit Money");
        System.out.println("7. Withdraw Money");
        System.out.println("8. Transfer Money");
        System.out.println("9. Exit");
        System.out.println("===========================================");
    }

    private void createUser() {
        System.out.print("Enter the user's full name: ");
        if (!scanner.hasNextLine()) {
            return;
        }

        String fullName = scanner.nextLine().trim();
        if (fullName.isEmpty()) {
            System.out.println("Full name cannot be blank.");
            return;
        }

        String userId = String.format("USR-%03d", nextUserNumber);
        users.add(new User(userId, fullName));
        nextUserNumber++;
        System.out.println("[SUCCESS] User created with ID " + userId + ".");
    }

    private void createWallet() {
        if (users.isEmpty()) {
            System.out.println("Create a user before creating a wallet.");
            return;
        }

        User user = selectUser();
        if (user == null) {
            return;
        }

        System.out.println("1. Personal Wallet");
        System.out.println("2. Merchant Wallet");
        int walletType = getNumberInput("Choose wallet type: ");
        if (walletType != 1 && walletType != 2) {
            System.out.println("Invalid wallet type. Wallet creation cancelled.");
            return;
        }

        BigDecimal initialBalance = readAmountAllowZero("Enter initial balance (UGX): ");
        if (initialBalance == null) {
            return;
        }

        try {
            WalletAccount wallet;
            if (walletType == 1) {
                BigDecimal dailyLimit = readAmount("Enter daily limit (UGX): ");
                if (dailyLimit == null) {
                    return;
                }

                String walletId = String.format("PERS-%03d", nextPersonalWalletNumber);
                wallet = new PersonalWallet(
                        walletId, user.getFullName(), initialBalance, dailyLimit);
                user.addAccount(wallet);
                wallets.add(wallet);
                nextPersonalWalletNumber++;
            } else {
                BigDecimal feePercentage = readDecimal("Enter fee percentage: ");
                if (feePercentage == null) {
                    return;
                }

                String walletId = String.format("MERCH-%03d", nextMerchantWalletNumber);
                wallet = new MerchantWallet(
                        walletId, user.getFullName(), initialBalance, feePercentage);
                user.addAccount(wallet);
                wallets.add(wallet);
                nextMerchantWalletNumber++;
            }

            System.out.println("[SUCCESS] " + wallet.getAccountType()
                    + " wallet created with ID " + wallet.getAccountId() + ".");
        } catch (IllegalArgumentException exception) {
            System.out.println("[REJECTED] Wallet was not created: " + exception.getMessage());
        }
    }

    private void viewUsers() {
        System.out.println();
        System.out.println("============== REGISTERED USERS ==============");

        if (users.isEmpty()) {
            System.out.println("No users have been created yet.");
            return;
        }

        for (User user : users) {
            System.out.println();
            System.out.println("User ID: " + user.getUserId());
            System.out.println("Name: " + user.getFullName());
            System.out.println("Number of wallets: " + user.getAccounts().size());
            for (WalletAccount wallet : user.getAccounts()) {
                System.out.println("  - " + wallet.getAccountId()
                        + " (" + wallet.getAccountType() + ")");
            }
        }
    }

    private void viewAllWallets() {
        System.out.println();
        System.out.println("================ WALLET ACCOUNTS ================");
        if (wallets.isEmpty()) {
            System.out.println("No wallets have been created yet.");
            return;
        }

        for (int i = 0; i < wallets.size(); i++) {
            WalletAccount wallet = wallets.get(i);
            System.out.println((i + 1) + ". " + wallet.getAccountId()
                    + " - " + wallet.getOwnerName()
                    + " - " + wallet.getAccountType()
                    + " - " + MoneyUtils.format(wallet.getBalance()));
        }
    }

    private void viewWalletDetails() {
        WalletAccount wallet = selectWallet();
        if (wallet == null) {
            return;
        }

        System.out.println();
        System.out.println("========== WALLET DETAILS ==========");
        System.out.println("Account ID: " + wallet.getAccountId());
        System.out.println("Owner: " + wallet.getOwnerName());
        System.out.println("Account Type: " + wallet.getAccountType());
        System.out.println("Balance: " + MoneyUtils.format(wallet.getBalance()));
        System.out.println("Transactions recorded: " + wallet.getTransactionHistory().size());
    }

    private void depositMoney() {
        WalletAccount wallet = selectWallet();
        if (wallet == null) {
            System.out.println("Deposit cancelled.");
            return;
        }

        BigDecimal amount = readAmount("Enter deposit amount (UGX): ");
        if (amount == null) {
            return;
        }

        BigDecimal oldBalance = wallet.getBalance();
        try {
            paymentProcessor.processDeposit(wallet, amount);
            System.out.println("[SUCCESS] Deposit completed.");
            System.out.println("Previous balance: " + MoneyUtils.format(oldBalance));
            System.out.println("New balance: " + MoneyUtils.format(wallet.getBalance()));
        } catch (InvalidAmountException exception) {
            System.out.println("[REJECTED] " + exception.getMessage());
        }
    }

    private void withdrawMoney() {
        WalletAccount wallet = selectWallet();
        if (wallet == null) {
            System.out.println("Withdrawal cancelled.");
            return;
        }

        BigDecimal amount = readAmount("Enter withdrawal amount (UGX): ");
        if (amount == null) {
            return;
        }

        BigDecimal oldBalance = wallet.getBalance();
        try {
            paymentProcessor.processWithdrawal(wallet, amount);
            System.out.println("[SUCCESS] Withdrawal completed.");
            System.out.println("Previous balance: " + MoneyUtils.format(oldBalance));
            System.out.println("New balance: " + MoneyUtils.format(wallet.getBalance()));
        } catch (InvalidAmountException | InsufficientFundsException
                 | DailyLimitExceededException exception) {
            System.out.println("[REJECTED] " + exception.getMessage());
        }
    }

    private void transferMoney() {
        System.out.println();
        System.out.println("========== TRANSFER MONEY ==========");
        WalletAccount sender = selectWallet();
        if (sender == null) {
            System.out.println("Transfer cancelled.");
            return;
        }

        System.out.println("Select the receiving wallet.");
        WalletAccount receiver = selectWallet();
        if (receiver == null) {
            System.out.println("Transfer cancelled.");
            return;
        }

        BigDecimal amount = readAmount("Enter transfer amount (UGX): ");
        if (amount == null) {
            return;
        }

        try {
            paymentProcessor.processTransfer(sender, receiver, amount);
            System.out.println("[SUCCESS] Transfer completed.");
            System.out.println("Amount transferred: " + MoneyUtils.format(amount));
            System.out.println("Sender balance: " + MoneyUtils.format(sender.getBalance()));
            System.out.println("Receiver balance: " + MoneyUtils.format(receiver.getBalance()));
        } catch (InsufficientFundsException | DailyLimitExceededException
                 | IllegalArgumentException exception) {
            System.out.println("[REJECTED] " + exception.getMessage());
        }
    }

    private void viewTransactionHistory() {
        WalletAccount wallet = selectWallet();
        if (wallet == null) {
            return;
        }

        List<Transaction> transactions = wallet.getTransactionHistory();
        System.out.println();
        System.out.println("========== TRANSACTION HISTORY ==========");
        System.out.println("Wallet: " + wallet.getAccountId());
        if (transactions.isEmpty()) {
            System.out.println("No transactions have been recorded.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println();
            System.out.println("Transaction ID: " + transaction.getTransactionId());
            System.out.println("Type: " + transaction.getTransactionType());
            System.out.println("Amount: " + MoneyUtils.format(transaction.getAmount()));
            System.out.println("Fee: " + MoneyUtils.format(transaction.getFee()));
            System.out.println("Status: " + transaction.getTransactionStatus());
            System.out.println("Time: " + transaction.getTimestamp());
            System.out.println("Details: " + transaction.getDescription());
        }
    }

    private WalletAccount selectWallet() {
        if (wallets.isEmpty()) {
            System.out.println("No wallets have been created yet.");
            return null;
        }

        System.out.println();
        System.out.println("========== SELECT WALLET ==========");
        for (int i = 0; i < wallets.size(); i++) {
            WalletAccount wallet = wallets.get(i);
            System.out.println((i + 1) + ". " + wallet.getAccountId()
                    + " - " + wallet.getOwnerName()
                    + " - " + MoneyUtils.format(wallet.getBalance()));
        }
        System.out.println("0. Cancel");

        int choice = getNumberInput("Choose wallet: ");
        if (choice == 0 || choice == -1) {
            return null;
        }
        if (choice < 1 || choice > wallets.size()) {
            System.out.println("Invalid wallet selection.");
            return null;
        }
        return wallets.get(choice - 1);
    }

    private User selectUser() {
        System.out.println();
        System.out.println("========== SELECT USER ==========");
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            System.out.println((i + 1) + ". " + user.getUserId()
                    + " - " + user.getFullName());
        }
        System.out.println("0. Cancel");

        int choice = getNumberInput("Choose user: ");
        if (choice == 0 || choice == -1) {
            return null;
        }
        if (choice < 1 || choice > users.size()) {
            System.out.println("Invalid user selection.");
            return null;
        }
        return users.get(choice - 1);
    }

    private BigDecimal readAmount(String prompt) {
        BigDecimal amount = readDecimal(prompt);
        if (amount != null && amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("[REJECTED] Amount must be greater than zero.");
            return null;
        }
        return amount;
    }

    private BigDecimal readAmountAllowZero(String prompt) {
        BigDecimal amount = readDecimal(prompt);
        if (amount != null && amount.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("[REJECTED] Initial balance cannot be negative.");
            return null;
        }
        return amount;
    }

    private BigDecimal readDecimal(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }

        String input = scanner.nextLine().trim();
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException exception) {
            System.out.println("[REJECTED] Please enter a valid numeric amount.");
            return null;
        }
    }

    private int getNumberInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return -1;
            }

            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}
