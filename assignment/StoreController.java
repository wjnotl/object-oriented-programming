package assignment;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class StoreController {
    private static Scanner scanner = new Scanner(System.in);
    private Store store;

    private static int page = 1;
    private static String sort = null;
    private static Category filterCategory = null;

    public StoreController(Store store) {
        this.store = store;
    }

    public void showMenu() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox(store.getName());
            System.out.println(store.getDescription() + "\n");
            System.out.println("[1] Sales report");
            System.out.println("[2] Manage products");
            System.out.println("[3] Manage orders");
            System.out.println("[4] Manage store");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                showReport();
            } else if (choice.equals("2")) {
                manageProducts();
            } else if (choice.equals("3")) {
                OrderItemController.browseOrderItems(store.getOrderItems(), "seller");
            } else if (choice.equals("4")) {
                if (showManageStoreMenu()) {
                    break;
                }
            } else if (choice.equalsIgnoreCase("b")) {
                break;
            } else {
                Main.printError("Invalid choice!");
            }
        }

    }

    private void showReport() {

        String report = null;

        while (true) {
            if (report == null) {
                Main.clearScreen();
                Main.printTitleBox("Sales report");
                System.out.println("[1] This month");
                System.out.println("[2] Last month");
                System.out.println("[3] Last 3 months");
                System.out.println("[4] Last 6 months");
                System.out.println("[5] Last year");
                System.out.println("[6] All time");
                System.out.println("[B] Back");
                System.out.print("\nEnter your choice: ");
                String choice = scanner.nextLine();

                if (choice.equals("1")) {
                    report = store.getReport(0, 1);
                } else if (choice.equals("2")) {
                    report = store.getReport(1, 1);
                } else if (choice.equals("3")) {
                    report = store.getReport(0, 3);
                } else if (choice.equals("4")) {
                    report = store.getReport(0, 6);
                } else if (choice.equals("5")) {
                    report = store.getReport(0, 12);
                } else if (choice.equals("6")) {
                    report = store.getReport(0, 0);
                } else if (choice.equalsIgnoreCase("b")) {
                    break;
                } else {
                    Main.printError("Invalid choice!");
                }
            }

            Main.clearScreen();
            System.out.println(report);
            System.out.println("\n[S] Save report");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("s")) {
                try {
                    FileWriter writer = new FileWriter("sales_report.txt");
                    writer.write(report);
                    writer.close();

                    Main.clearScreen();
                    System.out.println("Report saved successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                } catch (IOException e) {
                    Main.printError("Failed to save report!");
                }
            } else if (choice.equalsIgnoreCase("b")) {
                report = null;
            }
        }

    }

    public Product browseStoreProducts() {
        ArrayList<Product> productResults = store.getProductsWithVariants();
        ArrayList<Product> paginatedProducts = new ArrayList<Product>();
        if (sort != null) {
            ProductController.sortProducts(sort, productResults);
        } else {
            Product.sortByName(true, productResults);
        }

        int totalPages = PaginationHelper.getTotalPages(10, productResults.size());

        boolean changed = false;

        while (true) {
            if (changed) {
                changed = false;

                productResults = store.getProductsWithVariants();

                if (filterCategory != null) {
                    Product.filterByCategory(filterCategory, productResults);
                }

                if (sort != null) {
                    ProductController.sortProducts(sort, productResults);
                } else {
                    Product.sortByName(true, productResults);
                }

                totalPages = PaginationHelper.getTotalPages(10, productResults.size());
                page = 1;
            }

            Main.clearScreen();
            Main.printTitleBox(store.getName());
            System.out.println(store.getDescription() + "\n");

            paginatedProducts = PaginationHelper.getPaginatedItems(page, 10, productResults);
            System.out.println("Product List (Page " + page + " of " + totalPages + ")");

            ProductController.viewProducts(paginatedProducts);

            System.out.println("\n\nBrowse:");
            if (paginatedProducts.size() == 1) {
                System.out.println("[1] View product details");
            } else {
                System.out.println("[1 - " + paginatedProducts.size() + "] View product details");
            }
            System.out.println("[S] Sort");
            System.out.println("[C] Filter by Category");

            System.out.println("\nNavigation:");
            System.out.println("[P] Previous Page       [N] Next Page");
            System.out.println("[F] First Page          [L] Last Page");

            System.out.println("\n[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("p")) {
                if (page > 1) {
                    page--;
                } else {
                    Main.printError("You are already on the first page!");
                }
            } else if (choice.equalsIgnoreCase("n")) {
                if (page < totalPages) {
                    page++;
                } else {
                    Main.printError("You are already on the last page!");
                }
            } else if (choice.equalsIgnoreCase("f")) {
                page = 1;
            } else if (choice.equalsIgnoreCase("l")) {
                page = totalPages;
            } else if (choice.equalsIgnoreCase("s")) {
                String sortChoice = ProductController.chooseSort(productResults);
                if (sortChoice != null) {
                    page = 1;
                    sort = sortChoice;
                }
            } else if (choice.equalsIgnoreCase("c")) {
                Category chosenCategory = ProductController.chooseCategory();
                if (chosenCategory != filterCategory) {
                    filterCategory = chosenCategory;
                    changed = true;
                }
            } else if (choice.equalsIgnoreCase("b")) {
                page = 1;
                sort = null;
                filterCategory = null;
                return null;
            } else if (choice.matches("[1-9]\\d*")) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= paginatedProducts.size()) {
                        return paginatedProducts.get(choiceInt - 1);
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

    private void manageProducts() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Manage products");

            if (store.getProducts().size() == 0) {
                System.out.println("No products found in this store!\n");
            } else {
                int i = 1;
                for (Product product : store.getProducts()) {
                    System.out.println(i++ + ". " + product.getName());
                }
                if (store.getProducts().size() == 1) {
                    System.out.println("\n[1] Edit product");
                } else {
                    System.out.println("\n[1 - " + store.getProducts().size() + "] Edit product");
                }
            }

            System.out.println("[A] Add product");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("a")) {
                addProduct();
            } else if (choice.equals("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && store.getProducts().size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= store.getProducts().size()) {
                        new ProductController(store.getProducts().get(choiceInt - 1)).editProduct();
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

    private void addProduct() {

        String name = null;
        String description = null;
        Category category = null;

        while (true) {
            if (name == null) {
                description = null;

                Main.clearScreen();
                Main.printTitleBox("Add product");
                System.out.println("(Leave name blank to go back)");
                System.out.print("Enter product name: ");
                name = scanner.nextLine();

                if (name.isEmpty()) {
                    break;
                }

                String error = Product.validateName(name);
                if (error != null) {
                    Main.printError(error);
                    name = null;
                    continue;
                }
            }

            if (description == null) {
                category = null;

                Main.clearScreen();
                Main.printTitleBox("Add product");
                System.out.println("(Leave description blank to go back)");
                System.out.println("Enter product name: " + name);
                System.out.print("Enter product description: ");
                description = scanner.nextLine();

                if (description.isEmpty()) {
                    name = null;
                    continue;
                }

                String error = Product.validateDescription(description);
                if (error != null) {
                    Main.printError(error);
                    description = null;
                    continue;
                }
            }

            if (category == null) {
                Main.clearScreen();
                Main.printTitleBox("Add product");
                System.out.println("Choose category:");
                int i = 1;
                for (Category categoryObj : Category.getCategories()) {
                    System.out.println("[" + i++ + "] " + categoryObj.getName());
                }
                System.out.println("[B] Back");
                System.out.print("\nEnter your choice: ");
                String choice = scanner.nextLine();

                if (choice.equals("b")) {
                    description = null;
                    continue;
                } else if (choice.matches("[1-9]\\d*")) {
                    try {
                        int choiceInt = Integer.parseInt(choice);
                        if (choiceInt > 0 && choiceInt <= Category.getCategories().size()) {
                            category = Category.getCategories().get(choiceInt - 1);
                        } else {
                            Main.printError("Invalid choice!");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        Main.printError("Invalid choice!");
                        continue;
                    }
                } else {
                    Main.printError("Invalid choice!");
                    continue;
                }
            }

            Product product = store.addProduct(name, description, category);
            if (product == null) {
                return;
            }

            Main.clearScreen();
            System.out.println("Product added successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            new ProductController(product).editProduct();
            break;
        }

    }

    private boolean showManageStoreMenu() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Manage store");
            System.out.println("[1] Change store name");
            System.out.println("[2] Change store description");
            System.out.println("[3] Transfer ownership");
            System.out.println("[4] Delete store");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                if (changeStoreName()) {

                    return false;
                }
            } else if (choice.equals("2")) {
                if (changeStoreDescription()) {

                    return false;
                }
            } else if (choice.equals("3")) {
                if (transferOwnership()) {

                    return true;
                }
            } else if (choice.equals("4")) {
                if (deleteStore()) {
                    return true;
                }
            } else if (choice.equalsIgnoreCase("b")) {

                return false;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private boolean changeStoreName() {

        String name = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change store name");
            System.out.println("Original name: " + store.getName() + "\n");
            System.out.println("(Leave name blank to go back)");
            System.out.print("Enter store name: ");
            name = scanner.nextLine();

            if (name.isEmpty()) {

                return false;
            }

            String error = Store.validateStoreName(name);
            if (error != null) {
                Main.printError(error);
                name = null;
                continue;
            }

            store.setName(name);
            store.updateDb();

            Main.clearScreen();
            System.out.println("Store name changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();

            return true;
        }
    }

    private boolean changeStoreDescription() {

        String description = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change store description");
            System.out.println("Original description: " + store.getDescription() + "\n");
            System.out.println("(Leave description blank to go back)");
            System.out.print("Enter store description: ");
            description = scanner.nextLine();

            if (description.isEmpty()) {

                return false;
            }

            String error = Store.validateStoreDescription(description);
            if (error != null) {
                Main.printError(error);
                description = null;
                continue;
            }

            store.setDescription(description);
            store.updateDb();

            Main.clearScreen();
            System.out.println("Store description changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();

            return true;
        }
    }

    private boolean transferOwnership() {

        String username = null;
        String confirmUsername = null;
        String password = null;

        while (true) {
            if (username == null) {
                confirmUsername = null;

                Main.clearScreen();
                Main.printTitleBox("Transfer ownership");
                System.out.println("(Leave username blank to go back)");
                System.out.print("Enter new owner's username: ");
                username = scanner.nextLine();

                if (username.isEmpty()) {

                    return false;
                }

                if (username.equals(store.getSeller().getUsername())) {
                    Main.printError("New owner cannot be the same as the original owner!");
                    username = null;
                    continue;
                }

                User user = User.findByUsername(username);
                if (user == null || !(user instanceof Seller)) {
                    Main.printError("Cannot find seller with username \"" + username + "\"!");
                    username = null;
                    continue;
                }
            }

            if (confirmUsername == null) {
                password = null;

                Main.clearScreen();
                Main.printTitleBox("Transfer ownership");
                System.out.println("(Leave username blank to go back)");
                System.out.println("Enter new owner's username: " + username);
                System.out.print("Enter new owner's username again: ");
                confirmUsername = scanner.nextLine();

                if (confirmUsername.isEmpty()) {
                    username = null;
                    continue;
                }

                if (!username.equals(confirmUsername)) {
                    Main.printError("Usernames do not match!");
                    confirmUsername = null;
                    continue;
                }
            }

            if (password == null) {
                Main.clearScreen();
                Main.printTitleBox("Transfer ownership");
                System.out.println("(Leave password blank to go back)");
                System.out.println("Enter new owner's username: " + username);
                System.out.println("Enter new owner's username again: " + confirmUsername);
                System.out.print("Enter password: ");
                password = scanner.nextLine();

                if (password.isEmpty()) {
                    confirmUsername = null;
                    continue;
                }

                if (!store.getSeller().checkPassword(password)) {
                    Main.printError("Wrong password!");
                    password = null;
                    continue;
                }

            }

            if (!Main.showConfirmMessage("Are you sure you want to transfer ownership to \"" + username + "\"?")) {
                return false;
            }

            String error = store.getSeller().transferStoreOwnership(store, username);
            if (error != null) {
                Main.printError(error);

                return false;
            }

            Main.clearScreen();
            System.out.println("Store ownership transferred successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();

            return true;
        }
    }

    private boolean deleteStore() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Delete store");
            System.out.println("(Leave password blank to go back)");
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            if (password.isEmpty()) {
                return false;
            }

            if (!store.getSeller().checkPassword(password)) {
                Main.printError("Wrong password!");
                continue;
            }

            if (!Main.showConfirmMessage("Are you sure you want to delete this store?")) {
                return false;
            }

            store.getSeller().removeStore(store);
            Main.clearScreen();
            System.out.println("Store deleted successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            return true;
        }
    }
}
