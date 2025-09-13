package assignment;

import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class OrderController {
    private static Scanner scanner = new Scanner(System.in);
    private Order order;

    public OrderController(Order order) {
        this.order = order;
    }

    public void viewOrderDetails() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Order details");

            System.out.println("Order ID: " + order.getStringId());
            System.out.println(
                    "Order At: " + order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));

            if (order.getPayment() != null) {
                System.out.println("\n===== Payment Information =====");
                if (order.getPayment().getSourceAccount() instanceof Card) {
                    System.out.println("Payment Method: Debit Card");
                    System.out
                            .println("Card Number: " + ((Card) order.getPayment().getSourceAccount()).getCardNumber(true));
                } else if (order.getPayment().getSourceAccount() instanceof Bank) {
                    System.out.println("Payment Method: Bank Transfer");
                    System.out.println("Bank Name: " + ((Bank) order.getPayment().getSourceAccount()).getName());
                    System.out.println(
                            "Account Number: " + ((Bank) order.getPayment().getSourceAccount()).getAccountNumber());
                } else if (order.getPayment().getSourceAccount() instanceof CustomWallet) {
                    System.out.println("Payment Method: Custom Wallet");
                }
                System.out.println("Payment Status: " + order.getPayment().getStatus());
                System.out.println("Payment At: "
                        + order.getPayment().getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                System.out.println("Payment Processed At: "
                        + order.getPayment().getProcessedAt()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            }

            System.out.println("\n===== Shipping Information =====");
            System.out.println("Recipient: " + order.getOrderItems().get(0).getShipping().getRecipientName());
            System.out.println("Contact: " + order.getOrderItems().get(0).getShipping().getContactNumber());
            System.out.println("Address: " + order.getOrderItems().get(0).getShipping().getAddress());

            System.out.println("\nOrder Items:");

            OrderItemController.viewOrderItems(order.getOrderItems(), false, false);

            System.out.println("\nItem(s) Total: RM " + String.format("%.2f", order.calculateItemsTotal()));
            System.out.println("Shipping Fee: RM " + String.format("%.2f", order.getTotalShippingFee()));
            System.out.println(
                    "Total: RM " + String.format("%.2f", order.calculateItemsTotal() + order.getTotalShippingFee()));

            if (order.getOrderItems().size() == 1) {
                System.out.println("\n\n[1] View order item details");
            } else {
                System.out.println("\n\n[1 - " + order.getOrderItems().size() + "] View order item details");
            }

            if (order.getPayment() == null) {
                System.out.println("[P] Pay order");
                System.out.println("[C] Cancel order");
            }
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("p") && order.getPayment() == null) {
                if (payOrder()) {
                    break;
                }
            } else if (choice.equalsIgnoreCase("c") && order.getPayment() == null) {
                if (Main.showConfirmMessage("Are you sure you want to cancel this order?")) {
                    order.cancelOrder();
                    Main.clearScreen();
                    System.out.println("Order cancelled successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                    break;
                }
            } else if (choice.matches("[1-9]\\d*")) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= order.getOrderItems().size()) {
                        new OrderItemController(order.getOrderItems().get(choiceInt - 1)).viewOrderItemMenu(true);
                    } else {
                        Main.printError("Invalid choice!");
                    }
                } catch (NumberFormatException e) {
                    Main.printError("Invalid choice!");
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    public boolean payOrder() {
        Payment payment = new PaymentController(order.getCustomer().getCustomWallet())
                .startPayment(order.calculateItemsTotal() + order.getTotalShippingFee());

        if (payment == null) {
            return false;
        }

        order.setPayment(payment);
        order.updateDb();

        for (OrderItem orderItem : order.getOrderItems()) {
            orderItem.getShipping().setStatus("Preparing");
            orderItem.getShipping().updateDb();
        }

        for (OrderItem orderItem : order.getOrderItems()) {
            Variant variant = Variant.getVariantFromId(orderItem.getVariantId());
            if (variant != null) {
                order.getCustomer().getCart().deductItem(variant, orderItem.getQuantity());
            }
        }

        return true;
    }
}
