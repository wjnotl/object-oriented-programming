package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.sql.ResultSet;
import java.util.Scanner;

public class PaymentController {
    private static Scanner scanner = new Scanner(System.in);
    private CustomWallet customWallet;

    public PaymentController(CustomWallet customWallet) {
        this.customWallet = customWallet;
    }

    public Payment startPayment(double amount) {

        while (true) {
            TransactionAccount transactionAccount = chooseTransactionAccount();
            if (transactionAccount == null) {

                return null;
            }

            try (Connection conn = Main.getConnection();
                    PreparedStatement stm = conn.prepareStatement(
                            "INSERT INTO payment (amount, bank_id, card_number, custom_wallet_id, status) VALUES (?, ?, ?, ?, ?);",
                            Statement.RETURN_GENERATED_KEYS);) {

                stm.setDouble(1, amount);

                if (transactionAccount instanceof Bank) {
                    stm.setInt(2, ((Bank) transactionAccount).getId());
                    stm.setString(3, null);
                    stm.setNull(4, Types.INTEGER);
                } else if (transactionAccount instanceof Card) {
                    stm.setNull(2, Types.INTEGER);
                    stm.setString(3, ((Card) transactionAccount).getCardNumber());
                    stm.setNull(4, Types.INTEGER);
                } else if (transactionAccount instanceof CustomWallet) {
                    stm.setNull(2, Types.INTEGER);
                    stm.setString(3, null);
                    stm.setInt(4, customWallet.getId());
                }

                stm.setString(5, "Preparing");
                stm.executeUpdate();

                try (ResultSet keys = stm.getGeneratedKeys()) {
                    if (keys.next()) {
                        Payment payment = new Payment(keys.getInt(1), amount, transactionAccount);
                        String error = payment.process();
                        if (error != null) {
                            Main.printError(error);
                            continue;
                        }

                        Main.clearScreen();
                        System.out.println("Payment successful!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();

                        return payment;
                    } else {
                        throw new SQLException("Insert failed, no ID returned.");
                    }
                }
            } catch (SQLException e) {
                Main.printError("Add payment error! " + e.getMessage());
                return null;
            }
        }
    }

    private TransactionAccount chooseTransactionAccount() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Choose Payment Method");
            System.out.println("[1] Debit Card");
            System.out.println("[2] Bank Transfer");
            System.out.println("[3] Custom Wallet");
            System.out.println("[B] Back");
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
            } else if (choice.equals("3")) {
                return customWallet;
            } else if (choice.equalsIgnoreCase("b")) {
                return null;
            }
        }
    }
}
