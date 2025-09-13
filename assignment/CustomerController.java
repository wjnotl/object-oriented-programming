package assignment;

import java.util.ArrayList;

public class CustomerController extends UserController {
    private Customer customer;

    public CustomerController(Customer customer) {
        super(customer);
        this.customer = customer;
    }

    public void showMenu() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Welcome, " + customer.getUsername());
            System.out.println("[1] Browse products");
            System.out.println("[2] My cart");
            System.out.println("[3] My wishlist");
            System.out.println("[4] My orders");
            System.out.println("[5] My unpaid orders");
            System.out.println("[6] My wallet");
            System.out.println("[7] Accout settings");
            System.out.println("[L] Logout");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                startBrowsingProducts();
            } else if (choice.equals("2")) {
                new CartController(customer.getCart()).viewCart();
            } else if (choice.equals("3")) {
                viewWishlist();
            } else if (choice.equals("4")) {
                OrderItemController.browseOrderItems(customer.getOrderItems(), "customer");
            } else if (choice.equals("5")) {
                viewUnpaidOrders();
            } else if (choice.equals("6")) {
                new CustomWalletController(customer.getCustomWallet()).viewWallet();
            } else if (choice.equals("7")) {
                if (viewAccountSettings()) {
                    break;
                }
            } else if (choice.equalsIgnoreCase("l")) {
                if (Main.showConfirmMessage("Are you sure you want to logout?")) {
                    break;
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private void startBrowsingProducts() {
        while (true) {
            Product selectedProduct = ProductController.browseProducts();
            if (selectedProduct == null) {
                break;
            }

            handleProductPageAction(selectedProduct, false);
        }
    }

    private void handleProductPageAction(Product product, boolean fromStorePage) {
        while (true) {
            boolean inWishlist = customer.getWishlist().contains(product);
            Object result = new ProductController(product).viewProductPage(fromStorePage, inWishlist);
            if (result instanceof Product) {
                toggleProductInWishlist(product, inWishlist);
            } else if (result instanceof Store && !fromStorePage) {
                handleStorePageAction((Store) result);
            } else if (result instanceof Variant) {
                new CartController(customer.getCart()).addVariantToCart((Variant) result);
            } else {
                break;
            }
        }
    }

    private void handleStorePageAction(Store store) {
        while (true) {
            Product selectedProduct = new StoreController(store).browseStoreProducts();
            if (selectedProduct == null) {
                break;
            }

            handleProductPageAction(selectedProduct, true);
        }
    }

    private void toggleProductInWishlist(Product product, boolean inWishlist) {

        if (inWishlist) {
            if (!customer.removeProductFromWishlist(product)) {
                return;
            }
        } else {
            if (!customer.addProductToWishlist(product)) {
                return;
            }
        }

        Main.clearScreen();
        System.out
                .println("Product" + (inWishlist ? " removed from" : " added to") + " wishlist successfully!");
        System.out.println("Press Enter to continue...");
        scanner.nextLine();

    }

    private void viewWishlist() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("My wishlist");

            if (customer.getWishlist().size() == 0) {
                System.out.println("Your wishlist is empty!\n");
            } else {
                int i = 1;
                for (Product product : customer.getWishlist()) {
                    System.out.println(i++ + ". " + product.getName());
                }

                if (customer.getWishlist().size() == 1) {
                    System.out.println("\n\n[1] View product details");
                } else {
                    System.out.println("\n\n[1 - " + customer.getWishlist().size() + "] View product details");
                }
            }

            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && customer.getWishlist().size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= customer.getWishlist().size()) {
                        handleProductPageAction(customer.getWishlist().get(choiceInt - 1), false);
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

    private void viewUnpaidOrders() {

        ArrayList<Order> orders = customer.getOrders();
        orders.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));

        while (true) {
            ArrayList<Order> unpaidOrders = new ArrayList<Order>();

            for (Order order : orders) {
                order.cancelIfTimeout();
                if (order.getPayment() == null) {
                    unpaidOrders.add(order);
                }
            }
            Main.clearScreen();
            Main.printTitleBox("My unpaid orders");

            if (unpaidOrders.size() == 0) {
                System.out.println("You have no unpaid orders!\n");
            } else {
                int i = 1;
                for (Order order : unpaidOrders) {
                    System.out.println(i++ + ". " + order.getStringId());
                }

                if (unpaidOrders.size() == 1) {
                    System.out.println("\n\n[1] View order details");
                } else {
                    System.out.println("\n\n[1 - " + unpaidOrders.size() + "] View order details");
                }
            }
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && unpaidOrders.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= unpaidOrders.size()) {
                        new OrderController(unpaidOrders.get(choiceInt - 1)).viewOrderDetails();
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
}
