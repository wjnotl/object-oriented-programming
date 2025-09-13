package assignment;

import java.util.Scanner;

public class WithdrawalController {
    private static Scanner scanner = new Scanner(System.in);
    private CustomWallet customWallet;

    public WithdrawalController(CustomWallet customWallet) {
        this.customWallet = customWallet;
    }

    public void startWithdrawal() {

        if (customWallet.getBalance() < 10) {
            Main.printError("Insufficient balance to withdraw!");

            return;
        }

        double amount = getWithdrawalAmount();
        if (amount == 0) {

            return;
        }

        while (true) {
            Bank bank = BankController.getBankInfo();
            if (bank == null) {
                break;
            }

            String error = customWallet.withdraw(bank, amount);
            if (error != null) {
                Main.printError(error);
                continue;
            }

            Main.clearScreen();
            System.out.println("Withdrawal successful!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private double getWithdrawalAmount() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Withdrawal");
            System.out.println("Balance: RM " + String.format("%.2f", customWallet.getBalance()));
            System.out.println("(Leave amount blank to go back)");
            System.out.print("Enter amount to withdraw: RM ");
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
}
