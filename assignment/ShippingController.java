package assignment;

import java.util.ArrayList;
import java.util.Scanner;

public class ShippingController {
    private static Scanner scanner = new Scanner(System.in);
    private Shipping shipping;

    public ShippingController(Shipping shipping) {
        this.shipping = shipping;
    }

    public static Shipping getShippingInfo() {

        String recipientName = null;
        String contactNumber = null;
        String street = null;
        String city = null;
        String state = null;
        String postalCode = null;
        String country = null;

        while (true) {
            if (recipientName == null) {
                contactNumber = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave name blank to cancel checkout)");
                System.out.print("Enter recipient name: ");
                recipientName = scanner.nextLine();

                if (recipientName.isEmpty()) {

                    return null;
                }

                String error = Shipping.validateRecipientName(recipientName);
                if (error != null) {
                    Main.printError(error);
                    recipientName = null;
                    continue;
                }
            }

            if (contactNumber == null) {
                street = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave contact number blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.print("Enter contact number (+<country code> <number>): ");
                contactNumber = scanner.nextLine();

                if (contactNumber.isEmpty()) {
                    recipientName = null;
                    continue;
                }

                String error = Shipping.validateContactNumber(contactNumber);
                if (error != null) {
                    Main.printError(error);
                    contactNumber = null;
                    continue;
                }
            }

            if (street == null) {
                city = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave street blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.println("Enter contact number: " + contactNumber);
                System.out.print("Enter street: ");
                street = scanner.nextLine();

                if (street.isEmpty()) {
                    contactNumber = null;
                    continue;
                }

                String error = Address.validateStreet(street);
                if (error != null) {
                    Main.printError(error);
                    street = null;
                    continue;
                }
            }

            if (city == null) {
                state = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave city blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.println("Enter contact number: " + contactNumber);
                System.out.println("Enter street: " + street);
                System.out.print("Enter city: ");
                city = scanner.nextLine();

                if (city.isEmpty()) {
                    street = null;
                    continue;
                }

                String error = Address.validateCity(city);
                if (error != null) {
                    Main.printError(error);
                    city = null;
                    continue;
                }
            }

            if (state == null) {
                postalCode = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave state blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.println("Enter contact number: " + contactNumber);
                System.out.println("Enter street: " + street);
                System.out.println("Enter city: " + city);
                System.out.print("Enter state: ");
                state = scanner.nextLine();

                if (state.isEmpty()) {
                    city = null;
                    continue;
                }

                String error = Address.validateState(state);
                if (error != null) {
                    Main.printError(error);
                    state = null;
                    continue;
                }
            }

            if (postalCode == null) {
                country = null;

                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave postal code blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.println("Enter contact number: " + contactNumber);
                System.out.println("Enter street: " + street);
                System.out.println("Enter city: " + city);
                System.out.println("Enter state: " + state);
                System.out.print("Enter postal code: ");
                postalCode = scanner.nextLine();

                if (postalCode.isEmpty()) {
                    state = null;
                    continue;
                }

                String error = Address.validatePostalCode(postalCode);
                if (error != null) {
                    Main.printError(error);
                    postalCode = null;
                    continue;
                }
            }

            if (country == null) {
                Main.clearScreen();
                Main.printTitleBox("Shipping Information");
                System.out.println("(Leave country blank to go back)");
                System.out.println("Enter recipient name: " + recipientName);
                System.out.println("Enter contact number: " + contactNumber);
                System.out.println("Enter street: " + street);
                System.out.println("Enter city: " + city);
                System.out.println("Enter state: " + state);
                System.out.println("Enter postal code: " + postalCode);
                System.out.print("Enter country: ");
                country = scanner.nextLine();

                if (country.isEmpty()) {
                    postalCode = null;
                    continue;
                }

                String error = Address.validateCountry(country);
                if (error != null) {
                    Main.printError(error);
                    country = null;
                    continue;
                }
            }

            return new Shipping(0, recipientName, contactNumber, new Address(street, city, state, postalCode, country));
        }
    }

    public void requestForPickup() {
        ArrayList<DeliveryVendor> deliveryVendors = new ArrayList<DeliveryVendor>();
        for (User user : User.getUsers()) {
            if (user instanceof DeliveryVendor) {
                deliveryVendors.add((DeliveryVendor) user);
            }
        }

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Choose delivery vendor");

            int i = 1;
            for (DeliveryVendor deliveryVendor : deliveryVendors) {
                System.out.println("[" + i++ + "] " + deliveryVendor.getName());
            }

            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {

                return;
            } else if (choice.matches("[1-9]\\d*")) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= deliveryVendors.size()) {
                        shipping.setDeliveryVendor(deliveryVendors.get(choiceInt - 1));
                        shipping.updateDb();

                        Main.clearScreen();
                        System.out.println("Delivery vendor set successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                        return;

                    } else {
                        Main.printError("Invalid choice!");
                    }
                } catch (NumberFormatException e) {
                    Main.printError("Invalid choice!");
                }
            }
        }
    }

    public void setTrackingID() {
        String trackingID = null;
        String confirmTrackingID = null;

        while (true) {
            if (trackingID == null) {
                confirmTrackingID = null;

                Main.clearScreen();
                Main.printTitleBox("Set Tracking ID");
                System.out.println("(Leave tracking ID blank to go back)");
                System.out.print("Enter tracking ID: ");
                trackingID = scanner.nextLine();

                if (trackingID.isEmpty()) {
                    break;
                }

                String error = Shipping.validateTrackingID(trackingID);
                if (error != null) {
                    Main.printError(error);
                    trackingID = null;
                    continue;
                }
            }

            if (confirmTrackingID == null) {
                Main.clearScreen();
                Main.printTitleBox("Set Tracking ID");
                System.out.println("(Leave tracking ID blank to go back)");
                System.out.println("Enter tracking ID: " + trackingID);
                System.out.print("Enter tracking ID again: ");
                confirmTrackingID = scanner.nextLine();

                if (confirmTrackingID.isEmpty()) {
                    trackingID = null;
                    continue;
                }

                String error = Shipping.validateConfirmTrackingID(confirmTrackingID, trackingID);
                if (error != null) {
                    Main.printError(error);
                    confirmTrackingID = null;
                    continue;
                }
            }

            shipping.setTrackingID(trackingID);
            shipping.updateDb();

            Main.clearScreen();
            System.out.println("Tracking ID set successfully!");
            System.out.println("Press Enter to continue...");
            break;
        }
    }
}
