package assignment;

import java.util.Scanner;

public class TopUpController {
    private static Scanner scanner = new Scanner(System.in);
    private CustomWallet customWallet;

    public TopUpController(CustomWallet customWallet) {
        this.customWallet = customWallet;
    }

    public void startTopUp() {

        double amount = getTopUpAmount();
        if (amount == 0) {

            return;
        }

        while (true) {
            TransactionAccount transactionAccount = chooseTransactionAccount();
            if (transactionAccount == null) {
                break;
            }

            String error = customWallet.topUp(transactionAccount, amount);
            if (error != null) {
                Main.printError(error);
                continue;
            }

            Main.clearScreen();
            System.out.println("Wallet topped up successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private double getTopUpAmount() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Top up wallet");
            System.out.println("(Leave amount blank to go back)");
            System.out.print("Enter amount to top up: RM ");
            String amount = scanner.nextLine();

            if (amount.isEmpty()) {

                return 0;
            }

            if (amount.matches("[0-9]+\\.[0-9]{2}")) {
                try {
                    double amountDouble = Double.parseDouble(amount);
                    if (amountDouble < 10) {
                        Main.printError("Amount must be greater than RM 10.00!");
                        continue;
                    }

                    return amountDouble;
                } catch (NumberFormatException e) {
                    Main.printError("Amount too large! Please enter a lower amount.");
                }
            } else {
                Main.printError("Invalid price format!\nUse xx.xx format (e.g. RM 100.00)");
            }
        }
    }

    private TransactionAccount chooseTransactionAccount() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Choose Payment Method");
            System.out.println("[1] Debit Card");
            System.out.println("[2] Bank Transfer");
            System.out.println("[C] Cancel Top Up");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                Card card = CardController.getCardInfo();
                if (card != null) {

                    return card;
                }
            } else if (choice.equals("2")) {
                Bank bank = BankController.getBankInfo();
                if (bank != null) {

                    return bank;
                }
            } else if (choice.equalsIgnoreCase("c")) {
                if (Main.showConfirmMessage("Are you sure you want to cancel top up?")) {

                    return null;
                }
            }
        }
    }
}
