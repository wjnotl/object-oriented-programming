package assignment;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Card extends TransactionAccount {
    private String cardNumber;
    private String cvv;
    private String expiryDate;
    private boolean isBlocked;

    private static ArrayList<Card> cards = new ArrayList<Card>();

    private static final double TRANSACTION_FEE = 0.02;

    public Card() {
        this("", "", "", false, 0);
    }

    public Card(String cardNumber, String cvv, String expiryDate, boolean isBlocked, double balance) {
        super(balance);
        this.cardNumber = cardNumber;
        this.cvv = cvv;
        this.expiryDate = expiryDate;
        this.isBlocked = isBlocked;

        cards.add(this);
    }

    // getters
    public String getCardNumber() {
        return cardNumber;
    }

    public static ArrayList<Card> getCards() {
        return cards;
    }

    // methods
    public String getCardNumber(boolean showLastFour) {
        return "********..." + cardNumber.substring(cardNumber.length() - 4);
    }

    public String verify() {
        String error = Card.validateCardNumber(cardNumber);
        if (error != null) {
            return error;
        }

        error = Card.validateCVV(cvv);
        if (error != null) {
            return error;
        }

        error = Card.validateExpiryDate(expiryDate);
        if (error != null) {
            return error;
        }

        if (this.isBlocked) {
            return "Card blocked!";
        }

        return null;
    }

    public String charge(double amount) {
        String error = verify();
        if (error != null) {
            return error;
        }

        amount += amount * TRANSACTION_FEE;

        if (super.getBalance() < amount) {
            return "Insufficient funds!";
        }

        super.setBalance(super.getBalance() - amount);
        this.updateDb();
        return null;
    }

    public String deposit(double amount) {
        return "Deposit not supported!";
    }

    public static Card getCardFromNumber(String cardNumber) {
        for (Card card : cards) {
            if (card.cardNumber.equals(cardNumber)) {
                return card;
            }
        }
        return null;
    }

    public static Object getCard(String cardNumber, String cvv, String expiryDate) {
        for (Card card : cards) {
            if (card.cardNumber.equals(cardNumber)) {
                String error = card.verify();
                if (error != null) {
                    return error;
                }

                if (!card.cvv.equals(cvv)) {
                    return "Incorrect CVV!";
                }

                if (!card.expiryDate.equals(expiryDate)) {
                    return "Incorrect expiry date!";
                }

                return card;
            }
        }

        String error = Card.validateCardNumber(cardNumber);
        if (error != null) {
            return error;
        }

        error = Card.validateCVV(cvv);
        if (error != null) {
            return error;
        }

        error = Card.validateExpiryDate(expiryDate);
        if (error != null) {
            return error;
        }

        return "Card not found!";
    }

    public static String validateCardNumber(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("^\\d{16,19}$") || !isValidCardNumber(cardNumber)) {
            return "Invalid card number format!";
        }
        return null;
    }

    public static String validateCVV(String cvv) {
        if (cvv == null || !cvv.matches("^\\d{3,4}$")) {
            return "Invalid CVV!";
        }
        return null;
    }

    public static String validateExpiryDate(String expiryDate) {
        if (expiryDate == null || !expiryDate.matches("^\\d{2}/\\d{2}$")) {
            return "Invalid expiry date format!\nUse MM/YY\nExample: 01/30";
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            YearMonth expiry = YearMonth.parse(expiryDate, formatter);
            YearMonth now = YearMonth.now();

            if (expiry.isBefore(now)) {
                return "Card has expired!";
            }
        } catch (DateTimeParseException e) {
            return "Invalid expiry date!";
        }

        return null;
    }

    // luhn algorithm
    private static boolean isValidCardNumber(String cardNumber) {
        int sum = 0;
        boolean shouldDouble = false;

        // loop through the card number in reverse
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));

            if (shouldDouble) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9; // subtract 9 from numbers greater than 9
                }
            }

            sum += digit;
            shouldDouble = !shouldDouble; // alternate between doubling and not doubling

        }

        // check if the sum is divisible by 10
        return sum % 10 == 0;
    }

    public void updateDb() {
        try (Connection conn = Main.getConnection();
                PreparedStatement stm = conn.prepareStatement(
                        "UPDATE card SET balance = ? WHERE card_number = ?;");) {
            stm.setDouble(1, super.getBalance());
            stm.setString(2, cardNumber);
            stm.executeUpdate();
        } catch (SQLException e) {
            Main.printError("Update card error! " + e.getMessage());
        }
    }
}
