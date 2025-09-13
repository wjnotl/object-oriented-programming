package assignment;

import java.util.Scanner;

public class CardController {
    private static Scanner scanner = new Scanner(System.in);

    public static Card getCardInfo() {

        String cardNumber = null;
        String cvv = null;
        String expiryDate = null;

        while (true) {
            if (cardNumber == null) {
                cvv = null;

                Main.clearScreen();
                Main.printTitleBox("Card Information");
                System.out.println("(Leave card number blank to go back)");
                System.out.print("Enter card number: ");
                cardNumber = scanner.nextLine();

                if (cardNumber.isEmpty()) {

                    return null;
                }

                String error = Card.validateCardNumber(cardNumber);
                if (error != null) {
                    Main.printError(error);
                    cardNumber = null;
                    continue;
                }
            }

            if (cvv == null) {
                expiryDate = null;

                Main.clearScreen();
                Main.printTitleBox("Card Information");
                System.out.println("(Leave CVV blank to go back)");
                System.out.println("Enter card number: " + cardNumber);
                System.out.print("Enter CVV: ");
                cvv = scanner.nextLine();

                if (cvv.isEmpty()) {
                    cardNumber = null;
                    continue;
                }

                String error = Card.validateCVV(cvv);
                if (error != null) {
                    Main.printError(error);
                    cvv = null;
                    continue;
                }
            }

            if (expiryDate == null) {
                Main.clearScreen();
                Main.printTitleBox("Card Information");
                System.out.println("(Leave expiry date blank to go back)");
                System.out.println("Enter card number: " + cardNumber);
                System.out.println("Enter CVV: " + cvv);
                System.out.print("Enter expiry date (MM/YY): ");
                expiryDate = scanner.nextLine();

                if (expiryDate.isEmpty()) {
                    cvv = null;
                    continue;
                }

                String error = Card.validateExpiryDate(expiryDate);
                if (error != null) {
                    Main.printError(error);
                    expiryDate = null;
                    continue;
                }
            }

            Object card = Card.getCard(cardNumber, cvv, expiryDate);
            if (card instanceof String) {
                Main.printError((String) card);

                return null;
            } else if (!(card instanceof Card)) {
                Main.printError("Unknown error!");

                return null;
            }

            return (Card) card;
        }
    }
}
