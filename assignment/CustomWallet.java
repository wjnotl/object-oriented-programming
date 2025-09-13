package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CustomWallet extends TransactionAccount {
    private int id;
    private static ArrayList<CustomWallet> customWallets = new ArrayList<CustomWallet>();

    public CustomWallet() {
        this(0, 0);
    }

    public CustomWallet(int id, double balance) {
        super(balance);
        this.id = id;
        customWallets.add(this);
    }

    // getters
    public int getId() {
        return id;
    }

    // methods
    public String verify() {
        return null;
    }

    public String charge(double amount) {
        String error = verify();
        if (error != null) {
            return error;
        }

        if (super.getBalance() < amount) {
            return "Insufficient funds!";
        }

        super.setBalance(super.getBalance() - amount);
        this.updateDb();

        return null;
    }

    public String deposit(double amount) {
        String error = verify();
        if (error != null) {
            return error;
        }

        super.setBalance(super.getBalance() + amount);
        this.updateDb();
        
        return null;
    }

    public String topUp(TransactionAccount transactionAccount, double amount) {
        TopUp topUp = new TopUp(amount, transactionAccount, this);

        String error = topUp.process();
        if (error != null) {
            return error;
        }

        return null;
    }

    public String withdraw(TransactionAccount transactionAccount, double amount) {
        Withdrawal withdrawal = new Withdrawal(amount, this, transactionAccount);

        String error = withdrawal.process();
        if (error != null) {
            return error;
        }

        return null;
    }

    public void updateDb() {
        try (Connection conn = Main.getConnection();
                PreparedStatement stm = conn.prepareStatement(
                        "UPDATE custom_wallet SET balance = ? WHERE id = ?;");) {
            stm.setDouble(1, super.getBalance());
            stm.setInt(2, id);
            stm.executeUpdate();
        } catch (SQLException e) {
            Main.printError("Update wallet error! " + e.getMessage());
        }
    }

    public static CustomWallet getCustomWalletFromId(int id) {
        for (CustomWallet customWallet : customWallets) {
            if (customWallet.id == id) {
                return customWallet;
            }
        }
        return null;
    }
}
