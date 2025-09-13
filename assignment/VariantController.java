package assignment;

import java.util.Scanner;

public class VariantController {
    private static Scanner scanner = new Scanner(System.in);
    private Variant variant;

    public VariantController(Variant variant) {
        this.variant = variant;
    }

    public void editVariant() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Edit variant");

            System.out.println("Variant name: " + variant.getName());
            System.out.println("Variant price: " + String.format("RM %.2f", variant.getPrice()));
            System.out.println("Variant stock: " + variant.getStock());

            System.out.println("\n[N] Change variant name");
            System.out.println("[P] Change variant price");
            System.out.println("[S] Change variant stock");
            System.out.println("[D] Delete variant");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("b")) {
                break;
            } else if (choice.equals("n")) {
                changeVariantName();
            } else if (choice.equals("p")) {
                changeVariantPrice();
            } else if (choice.equals("s")) {
                changeVariantStock();
            } else if (choice.equals("d")) {
                if (Main.showConfirmMessage("Are you sure you want to delete this variant?")) {
                    variant.getProduct().removeVariant(variant);
                    Main.clearScreen();
                    System.out.println("Variant deleted successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                    break;
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }

    }

    private void changeVariantName() {

        String name = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change variant name");
            System.out.println("Original name: " + variant.getName());
            System.out.println("(Leave name blank to go back)");
            System.out.print("Enter variant name: ");
            name = scanner.nextLine();

            if (name.isEmpty()) {
                break;
            }

            String error = Variant.validateName(variant.getProduct(), name);
            if (error != null) {
                Main.printError(error);
                name = null;
                continue;
            }

            variant.setName(name);
            variant.updateDb();
            variant.updateOrderItemVariantName(name);

            Main.clearScreen();
            System.out.println("Variant name changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private void changeVariantPrice() {

        String price = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change variant price");
            System.out.println("Original price: " + String.format("RM %.2f", variant.getPrice()));
            System.out.println("(Leave price blank to go back)");
            System.out.print("Enter variant price: RM ");
            price = scanner.nextLine();

            if (price.isEmpty()) {
                break;
            }

            String error = Variant.validatePrice(price);
            if (error != null) {
                Main.printError(error);
                price = null;
                continue;
            }

            variant.setPrice(Double.parseDouble(price));
            variant.updateDb();

            Main.clearScreen();
            System.out.println("Variant price changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private void changeVariantStock() {

        String stock = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change variant stock");
            System.out.println("Original stock: " + variant.getStock());
            System.out.println("(Leave stock blank to go back)");
            System.out.print("Enter variant stock: ");
            stock = scanner.nextLine();

            if (stock.isEmpty()) {
                break;
            }

            String error = Variant.validateStock(stock);
            if (error != null) {
                Main.printError(error);
                stock = null;
                continue;
            }

            variant.setStock(Integer.parseInt(stock));
            variant.updateDb();
            
            Main.clearScreen();
            System.out.println("Variant stock changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }
}
