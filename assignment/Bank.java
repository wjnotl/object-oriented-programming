package assignment;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bank extends TransactionAccount {
    private int id;
    private String name;
    private String accountNumber;
    private String pinCode;
    private boolean isClosed;
    private boolean isBlocked;

    private static ArrayList<Bank> banks = new ArrayList<Bank>();

    public static final List<String> BANK_NAMES = List.of("Maybank", "CIMB Bank", "Public Bank",
            "RHB Bank", "Hong Leong Bank",
            "AmBank", "Bank Islam", "Bank Muamalat", "Bank Rakyat", "HSBC Bank Malaysia",
            "OCBC Bank", "UOB Bank", "Standard Chartered Bank Malaysia",
            "Alliance Bank", "Affin Bank", "Citibank Malaysia", "Agrobank",
            "Kuwait Finance House", "Al Rajhi Bank Malaysia");

    public Bank() {
        this(0, "", "", "", false, false, 0);
    }

    public Bank(int id, String name, String accountNumber, String pinCode, boolean isClosed, boolean isBlocked,
            double balance) {
        super(balance);
        this.id = id;
        this.name = name;
        this.accountNumber = accountNumber;
        this.pinCode = pinCode;
        this.isClosed = isClosed;
        this.isBlocked = isBlocked;

        banks.add(this);
    }

    // getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    // methods
    public String verify() {
        String error = Bank.validateBankName(name);
        if (error != null) {
            return error;
        }

        error = Bank.validateAccountNumber(accountNumber);
        if (error != null) {
            return error;
        }

        error = Bank.validatePinCode(pinCode);
        if (error != null) {
            return error;
        }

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

        if (this.isBlocked) {
            return "Account blocked!";
        }

        if (this.isClosed) {
            return "Account closed!";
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

        if (this.isBlocked) {
            return "Account blocked!";
        }

        if (this.isClosed) {
            return "Account closed!";
        }

        super.setBalance(super.getBalance() + amount);
        this.updateDb();
        return null;
    }

    public static String validateBankName(String bankName) {
        if (bankName == null || !bankName.matches("^[a-zA-Z0-9\\s]+$")) {
            return "Invalid bank name!";
        }

        if (!BANK_NAMES.contains(bankName)) {
            return "Unsupported bank!";
        }

        return null;
    }

    public static String validateAccountNumber(String accountNumber) {
        if (accountNumber == null || !accountNumber.matches("\\d{10,16}")) {
            return "Invalid account number!";
        }
        return null;
    }

    public static String validatePinCode(String pinCode) {
        if (pinCode == null || !pinCode.matches("\\d{6}")) {
            return "Invalid PIN code!";
        }
        return null;
    }

    public static Bank getBankFromId(int id) {
        for (Bank bank : banks) {
            if (bank.id == id) {
                return bank;
            }
        }
        return null;
    }

    public static Object getBank(String bankName, String accountNumber, String pinCode) {
        for (Bank bank : banks) {
            if (bank.name.equals(bankName) && bank.accountNumber.equals(accountNumber)) {
                String error = bank.verify();
                if (error != null) {
                    return error;
                }

                if (!bank.pinCode.equals(pinCode)) {
                    return "Incorrect PIN code!";
                }

                return bank;
            }
        }

        String error = Bank.validateBankName(bankName);
        if (error != null) {
            return error;
        }

        error = Bank.validateAccountNumber(accountNumber);
        if (error != null) {
            return error;
        }

        error = Bank.validatePinCode(pinCode);
        if (error != null) {
            return error;
        }

        return "Bank account not found!";
    }

    public void updateDb() {
        try (Connection conn = Main.getConnection();
                PreparedStatement stm = conn.prepareStatement(
                        "UPDATE bank SET balance = ? WHERE id = ?;");) {
            stm.setDouble(1, super.getBalance());
            stm.setInt(2, id);
            stm.executeUpdate();
        } catch (SQLException e) {
            Main.printError("Update bank error! " + e.getMessage());
        }
    }
}
