package assignment;

import java.util.Scanner;

public class CustomWalletController {
    private static Scanner scanner = new Scanner(System.in);
    private CustomWallet customWallet;

    public CustomWalletController(CustomWallet customWallet) {
        this.customWallet = customWallet;
    }

    public void viewWallet() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("My wallet");

            System.out.println("Balance: RM " + String.format("%.2f", this.customWallet.getBalance()));

            System.out.println("\n[T] Top up");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("t")) {
                new TopUpController(this.customWallet).startTopUp();
            } else {
                Main.printError("Invalid choice!");
            }
        }

    }
}
