package assignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class CartController {
    private static Scanner scanner = new Scanner(System.in);
    private Cart cart;

    public CartController(Cart cart) {
        this.cart = cart;
    }

    public void addVariantToCart(Variant variant) {

        if (variant.getStock() <= 0) {
            Main.printError("Not enough stock!");

            return;
        }

        if (cart.getItems().containsKey(variant)) {
            if (cart.getItems().get(variant) >= Cart.MAX_QUANTITY) {
                Main.printError("You have reached the maximum quantity for this variant!");

                return;
            }
        } else {
            if (cart.getItems().size() >= Cart.MAX_ITEMS) {
                Main.printError("You have reached the maximum number of items in your cart!");

                return;
            }
        }

        String quantity = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Add to cart");
            System.out.println("Product: " + variant.getProduct().getName());
            System.out.println("Variant: " + variant.getName());
            System.out.printf("Price: RM %.2f\n", variant.getPrice());
            System.out.println("Stock: " + variant.getStock());

            if (cart.getItems().containsKey(variant)) {
                int currentQuantity = cart.getItems().get(variant);
                System.out.println("\n===== There " + (currentQuantity == 1 ? "is " : "are ") + currentQuantity
                        + " of this item in your cart =====");
            }

            System.out.println("\n(Leave quantity blank to go back)");
            System.out.print("Enter quantity to add: ");
            quantity = scanner.nextLine();

            if (quantity.isEmpty()) {
                break;
            }

            if (quantity.equals("0")) {
                Main.printError("Quantity cannot be zero!");
            } else if (quantity.matches("[1-9]\\d*")) {
                try {
                    int quantityInt = Integer.parseInt(quantity);
                    String error = cart.addItem(variant, quantityInt);
                    if (error != null) {
                        Main.printError(error);
                        continue;
                    }

                    Main.clearScreen();
                    System.out.println("Item added to cart successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                    break;
                } catch (NumberFormatException e) {
                    Main.printError("Invalid number!");
                    continue;
                }
            } else {
                Main.printError("Invalid number!");
            }
        }

    }

    public void viewCart() {
        HashMap<Variant, Integer> cartItems = cart.getItems();
        ArrayList<Variant> cartItemsArray = new ArrayList<Variant>(cartItems.keySet());
        cartItemsArray.sort((v1, v2) -> v1.getProduct().getName().compareTo(v2.getProduct().getName()));
        boolean getCart = false;

        while (true) {
            if (cart.adjustCartQuantities()) {
                Main.clearScreen();
                System.out.println("Some item quantities in your cart have been adjusted due to stock limitations");
                System.out.println("Press Enter to continue...");
                scanner.nextLine();
                getCart = true;
            }

            if (getCart) {
                getCart = false;
                cartItems = cart.getItems();
                cartItemsArray = new ArrayList<Variant>(cartItems.keySet());
                cartItemsArray.sort((v1, v2) -> v1.getProduct().getName().compareTo(v2.getProduct().getName()));
            }

            Main.clearScreen();
            Main.printTitleBox("My cart");

            if (cartItemsArray.size() > 0) {
                System.out.println("=".repeat(79));
                System.out.printf("| %-3s | %-35s | %-20s | %8s |\n", "NO.", "PRODUCT NAME", "VARIANT NAME",
                        "QUANTITY");
                System.out.println("=".repeat(79));

                for (int i = 0; i < cartItemsArray.size(); i++) {
                    Variant variant = cartItemsArray.get(i);
                    int quantity = cartItems.get(variant);

                    System.out.printf("| %-3s | %-35s | %-20s | %8s |\n", i + 1 + ".", variant.getProduct().getName(35),
                            variant.getName(20), quantity);
                }
                System.out.println("=".repeat(79));

                if (cartItemsArray.size() == 1) {
                    System.out.println("\n[1] Edit quantity");
                } else {
                    System.out.println("\n[1 - " + cartItemsArray.size() + "] Edit quantity");
                }
                System.out.println("[C] Clear cart");
                System.out.println("[O] Checkout");
            } else {
                System.out.println("Your cart is empty!\n");
            }

            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("c") && cartItemsArray.size() > 0) {
                if (Main.showConfirmMessage("Are you sure you want to clear your cart?")) {
                    cart.clearCart();
                    getCart = true;
                }
            } else if (choice.equalsIgnoreCase("o") && cartItemsArray.size() > 0) {
                if (startCheckout()) {
                    break;
                }
            } else if (choice.matches("[1-9]\\d*") && cartItemsArray.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= cartItemsArray.size()) {
                        Variant variant = cartItemsArray.get(choiceInt - 1);
                        if (updateCart(variant)) {
                            getCart = true;
                        }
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

    private boolean updateCart(Variant variant) {

        String quantity = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Update cart");
            System.out.println("Product: " + variant.getProduct().getName());
            System.out.println("Variant: " + variant.getName());
            System.out.printf("Price: RM %.2f\n", variant.getPrice());
            System.out.println("Stock: " + variant.getStock());

            int currentQuantity = cart.getItems().get(variant);
            System.out.println("\n===== There " + (currentQuantity == 1 ? "is " : "are ") + currentQuantity
                    + " of this item in your cart =====");
            System.out.println("(Leave quantity blank to go back)");
            System.out.print("Enter new quantity (0 to remove): ");
            quantity = scanner.nextLine();

            if (quantity.isEmpty()) {

                return false;
            }

            if (quantity.matches("\\d+")) {
                try {
                    int quantityInt = Integer.parseInt(quantity);
                    String error = cart.updateItem(variant, quantityInt);
                    if (error != null) {
                        Main.printError(error);
                        continue;
                    }

                    Main.clearScreen();
                    System.out.println("Cart item updated successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();

                    return true;
                } catch (NumberFormatException e) {
                    Main.printError("Number too large!");
                    continue;
                }

            } else {
                Main.printError("Invalid number!");
            }
        }
    }

    private boolean startCheckout() {
        Shipping shipping = ShippingController.getShippingInfo();
        if (shipping == null) {
            return false;
        }

        if (!confirmCheckout()) {
            return false;
        }

        Order order = cart.checkout(shipping);
        return new OrderController(order).payOrder();
    }

    private boolean confirmCheckout() {

        HashMap<Variant, Integer> cartItems = cart.getItems();
        ArrayList<Variant> cartItemsArray = new ArrayList<Variant>(cartItems.keySet());
        cartItemsArray.sort((v1, v2) -> v1.getProduct().getName().compareTo(v2.getProduct().getName()));

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Checkout");

            if (cart.getItems().size() == 0) {

                return false;
            }

            System.out.println("=".repeat(90));
            System.out.printf("| %-35s | %-20s | %8s | %14s |\n", "PRODUCT NAME", "VARIANT NAME", "QUANTITY",
                    "SUBTOTAL");
            System.out.println("=".repeat(90));

            for (Variant variant : cartItemsArray) {
                int quantity = cartItems.get(variant);
                double subtotal = quantity * variant.getPrice();

                System.out.printf("| %-35s | %-20s | %8s | %14s |\n", variant.getProduct().getName(35),
                        variant.getName(20), quantity, String.format("RM %.2f", subtotal));
            }
            double total = cart.calculateTotal();
            double shippingFee = cart.calculateShippingFee();

            System.out.println("=".repeat(90));
            System.out.printf("| %-69s | %14s |\n", "ITEM(S) TOTAL", String.format("RM %.2f", total));
            System.out.printf("| %-69s | %14s |\n", "SHIPPING FEE", String.format("RM %.2f", shippingFee));
            System.out.println("=".repeat(90));
            System.out.printf("| %-69s | %14s |\n", "TOTAL", String.format("RM %.2f", total + shippingFee));
            System.out.println("=".repeat(90));

            System.out.print("\n\nDo you want to checkout? (Y/N): ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("y")) {

                return true;
            } else if (choice.equalsIgnoreCase("n")) {

                return false;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }
}
