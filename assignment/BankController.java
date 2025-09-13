package assignment;

import java.util.Scanner;

public class BankController {
    private static Scanner scanner = new Scanner(System.in);

    public static Bank getBankInfo() {

        String bankName = null;
        String accountNumber = null;
        String pinCode = null;

        while (true) {
            if (bankName == null) {
                accountNumber = null;

                Main.clearScreen();
                Main.printTitleBox("Bank Information");
                int i = 1;
                for (String name : Bank.BANK_NAMES) {
                    System.out.println("[" + i++ + "] " + name);
                }
                System.out.println("[B] Back");
                System.out.print("\nEnter your choice: ");
                String choice = scanner.nextLine();

                if (choice.equalsIgnoreCase("b")) {

                    return null;
                }

                if (choice.matches("[1-9]\\d*")) {
                    try {
                        int choiceInt = Integer.parseInt(choice);
                        if (choiceInt > 0 && choiceInt <= Bank.BANK_NAMES.size()) {
                            bankName = Bank.BANK_NAMES.get(choiceInt - 1);
                        } else {
                            Main.printError("Invalid choice!");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        Main.printError("Invalid choice!");
                        continue;
                    }
                } else {
                    Main.printError("Invalid choice!");
                    continue;
                }

                String error = Bank.validateBankName(bankName);
                if (error != null) {
                    Main.printError(error);
                    continue;
                }
            }

            if (accountNumber == null) {
                pinCode = null;

                Main.clearScreen();
                Main.printTitleBox("Bank Information");
                System.out.println("(Leave account number blank to go back)");
                System.out.println("Bank name: " + bankName);
                System.out.print("Enter account number: ");
                accountNumber = scanner.nextLine();

                if (accountNumber.isEmpty()) {
                    bankName = null;
                    continue;
                }

                String error = Bank.validateAccountNumber(accountNumber);
                if (error != null) {
                    Main.printError(error);
                    accountNumber = null;
                    continue;
                }
            }

            if (pinCode == null) {
                Main.clearScreen();
                Main.printTitleBox("Bank Information");
                System.out.println("(Leave PIN code blank to go back)");
                System.out.println("Bank name: " + bankName);
                System.out.println("Enter account number: " + accountNumber);
                System.out.print("Enter PIN code: ");
                pinCode = scanner.nextLine();

                if (pinCode.isEmpty()) {
                    bankName = null;
                    continue;
                }

                String error = Bank.validatePinCode(pinCode);
                if (error != null) {
                    Main.printError(error);
                    pinCode = null;
                    continue;
                }
            }

            Object bank = Bank.getBank(bankName, accountNumber, pinCode);
            if (bank instanceof String) {
                Main.printError((String) bank);

                return null;
            } else if (!(bank instanceof Bank)) {
                Main.printError("Unknown error!");

                return null;
            }

            return (Bank) bank;
        }
    }

}
