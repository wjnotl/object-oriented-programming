package assignment;

import java.util.ArrayList;
import java.util.Scanner;

public class ProductController {
    private static Scanner scanner = new Scanner(System.in);
    private Product product;

    private static int page = 1;
    private static String keyword = "";
    private static String sort = null;
    private static Category filterCategory = null;

    public ProductController(Product product) {
        this.product = product;
    }

    public static Product browseProducts() {
        ArrayList<Product> productResults = Product.getBrowsableProduct();
        if (filterCategory != null) {
            Product.filterByCategory(filterCategory, productResults);
        }
        if (sort != null) {
            sortProducts(sort, productResults);
        } else {
            Product.sortByName(true, productResults);
        }
        ArrayList<Product> paginatedProducts = new ArrayList<Product>();
        int totalPages = PaginationHelper.getTotalPages(10, productResults.size());

        boolean changed = false;

        while (true) {
            if (changed) {
                changed = false;

                if (keyword.length() > 0) {
                    productResults = Product.searchByName(keyword);
                } else {
                    productResults = Product.getBrowsableProduct();
                }

                if (filterCategory != null) {
                    Product.filterByCategory(filterCategory, productResults);
                }

                if (sort != null) {
                    sortProducts(sort, productResults);
                } else {
                    Product.sortByName(true, productResults);
                }

                totalPages = PaginationHelper.getTotalPages(10, productResults.size());
                page = 1;
            }

            Main.clearScreen();
            if (keyword.length() == 0) {
                Main.printTitleBox("All Products");
            } else {
                Main.printTitleBox("Search results for \"" + keyword + "\"");
            }

            if (productResults.size() == 0) {
                System.out.println("No products found!");
                System.out.println("\n\nBrowse:");
                System.out.println("[K] Keyword Search");
                System.out.println("[C] Filter by Category");
            } else {
                paginatedProducts = PaginationHelper.getPaginatedItems(page, 10, productResults);
                System.out.println("Product List (Page " + page + " of " + totalPages + ")");

                ProductController.viewProducts(paginatedProducts);

                System.out.println("\n\nBrowse:");
                if (paginatedProducts.size() == 1) {
                    System.out.println("[1] View product details");
                } else {
                    System.out.println("[1 - " + paginatedProducts.size() + "] View product details");
                }
                System.out.println("[K] Keyword Search");
                System.out.println("[S] Sort");
                System.out.println("[C] Filter by Category");

                System.out.println("\nNavigation:");
                System.out.println("[P] Previous Page       [N] Next Page");
                System.out.println("[F] First Page          [L] Last Page");
            }

            System.out.println("\n[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                page = 1;
                keyword = "";
                sort = null;
                filterCategory = null;
                return null;
            } else if (choice.equalsIgnoreCase("c")) {
                Category chosenCategory = chooseCategory();
                if (chosenCategory != filterCategory) {
                    filterCategory = chosenCategory;
                    changed = true;
                }
            } else if (choice.equalsIgnoreCase("k")) {
                keyword = enterSearchProductKeyword();
                changed = true;
            } else if (choice.equalsIgnoreCase("s")) {
                String sortChoice = chooseSort(productResults);
                if (sortChoice != null) {
                    sort = sortChoice;
                    changed = true;
                }
            } else if (choice.matches("[1-9]\\d*") && productResults.size() > 0) {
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
            } else if (productResults.size() > 0) {
                handleNavigationChoice(choice, totalPages);
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private static void handleNavigationChoice(String choice, int totalPages) {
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
        } else {
            Main.printError("Invalid choice!");
        }
    }

    public static String chooseSort(ArrayList<Product> productResults) {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Sort Products");
            System.out.println("[1] Name (A-Z)");
            System.out.println("[2] Name (Z-A)");
            System.out.println("[3] Category (A-Z)");
            System.out.println("[4] Category (Z-A)");
            System.out.println("[5] Price (Low to High)");
            System.out.println("[6] Price (High to Low)");
            System.out.println("[7] Sold (Low to High)");
            System.out.println("[8] Sold (High to Low)");
            System.out.println("[9] Newest");
            System.out.println("[10] Oldest");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                return null;
            } else if (choice.equals("1") || choice.equals("2") || choice.equals("3") || choice.equals("4")
                    || choice.equals("5") || choice.equals("6") || choice.equals("7") || choice.equals("8")
                    || choice.equals("9") || choice.equals("10")) {
                sortProducts(choice, productResults);
                return choice;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    public static void sortProducts(String choice, ArrayList<Product> productResults) {
        if (choice.equals("1")) {
            Product.sortByName(true, productResults);
        } else if (choice.equals("2")) {
            Product.sortByName(false, productResults);
        } else if (choice.equals("3")) {
            Product.sortByCategory(true, productResults);
        } else if (choice.equals("4")) {
            Product.sortByCategory(false, productResults);
        } else if (choice.equals("5")) {
            Product.sortByPrice(true, productResults);
        } else if (choice.equals("6")) {
            Product.sortByPrice(false, productResults);
        } else if (choice.equals("7")) {
            Product.sortBySold(true, productResults);
        } else if (choice.equals("8")) {
            Product.sortBySold(false, productResults);
        } else if (choice.equals("9")) {
            Product.sortByTime(false, productResults);
        } else if (choice.equals("10")) {
            Product.sortByTime(true, productResults);
        }
    }

    public static Category chooseCategory() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Choose category filter");

            ArrayList<Category> categories = Category.getCategories();
            int i = 1;
            for (Category category : categories) {
                System.out.println("[" + i++ + "] " + category.getName());
            }
            System.out.println("[R] Reset Filter");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("b")) {
                return filterCategory;
            } else if (choice.equals("r")) {
                return null;
            } else if (choice.matches("[1-9]\\d*")) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= categories.size()) {
                        return categories.get(choiceInt - 1);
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

    private static String enterSearchProductKeyword() {
        Main.clearScreen();
        Main.printTitleBox("Search Products");
        System.out.println("(Leave keyword blank to browse all products)");
        System.out.print("Enter search keyword: ");

        String keyword = scanner.nextLine();

        return keyword;
    }

    public static void viewProducts(ArrayList<Product> productResults) {
        System.out.println("=".repeat(108));
        System.out.printf("| %-3s | %-35s | %-15s | %13s - %-13s | %10s |\n", "NO.", "NAME", "CATEGORY",
                "MIN PRICE",
                "MAX PRICE", "TOTAL SOLD");
        System.out.println("=".repeat(108));

        int i = 1;
        for (Product product : productResults) {
            System.out.printf("| %-3s | %s\n", i++ + ".", product);
        }
        System.out.println("=".repeat(108));
    }

    private void viewProductVariants() {
        ArrayList<Variant> variants = product.getVariants();
        if (variants.size() == 0) {
            System.out.println("No variants found!\n");
        } else {
            System.out.println("=".repeat(59));
            System.out.printf("| %-3s | %-20s | %-13s | %-10s |\n", "NO.", "VARIANT NAME", "PRICE", "STOCK");
            System.out.println("=".repeat(59));

            for (int i = 0; i < variants.size(); i++) {
                System.out.printf("| %-3s | %s\n", i + 1 + ".", variants.get(i));
            }
            System.out.println("=".repeat(59));
        }
    }

    public Object viewProductPage(boolean fromStorePage, boolean inWishlist) {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox(product.getName());
            System.out.println(product.getDescription() + "\n");

            System.out.println("Category: " + product.getCategory().getName());
            System.out.println("Store: " + product.getStore().getName() + "\n");

            viewProductVariants();

            ArrayList<Variant> variants = product.getVariants();
            if (variants.size() == 1) {
                System.out.println("\n[1] Add to cart");
            } else if (variants.size() > 1) {
                System.out.println("\n[1 - " + variants.size() + "] Add to cart");
            }

            if (!fromStorePage) {
                System.out.println("[S] View store");
            }
            System.out.println("[W] " + (inWishlist ? "Remove from wishlist" : "Add to wishlist"));
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("s") && !fromStorePage) {

                return product.getStore();
            } else if (choice.equalsIgnoreCase("w")) {

                return product;
            } else if (choice.equalsIgnoreCase("b")) {

                return null;
            } else if (choice.matches("[1-9]\\d*") && variants.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= variants.size()) {
                        return variants.get(choiceInt - 1);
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

    public void editProduct() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Edit product");

            System.out.println("Name: " + product.getName());
            System.out.println("\nDescription: " + product.getDescription());
            System.out.println("\nCategory: " + product.getCategory().getName());

            viewProductVariants();

            ArrayList<Variant> variants = product.getVariants();
            if (variants.size() == 1) {
                System.out.println("\n[1] Edit variant");
            } else if (variants.size() > 1) {
                System.out.println("\n[1 - " + variants.size() + "] Edit variant");
            }

            if (variants.size() < Product.MAX_VARIANTS) {
                System.out.println("[A] Add variant");
            }
            System.out.println("[N] Change product name");
            System.out.println("[D] Change product description");
            System.out.println("[C] Change product category");
            System.out.println("[R] Remove product");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("a") && variants.size() < Product.MAX_VARIANTS) {
                addVariant();
            } else if (choice.equals("n")) {
                changeProductName();
            } else if (choice.equals("d")) {
                changeProductDescription();
            } else if (choice.equals("c")) {
                changeProductCategory();
            } else if (choice.equals("r")) {
                if (Main.showConfirmMessage("Are you sure you want to delete \"" + product.getName() + "\"?")) {
                    product.getStore().removeProduct(product);
                    Main.clearScreen();
                    System.out.println("Product deleted successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();

                    break;
                }
            } else if (choice.equals("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && variants.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= variants.size()) {
                        new VariantController(variants.get(choiceInt - 1)).editVariant();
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

    private void addVariant() {

        String name = null;
        String price = null;
        String stock = null;

        while (true) {
            if (name == null) {
                price = null;

                Main.clearScreen();
                Main.printTitleBox("Add variant");
                System.out.println("(Leave name blank to go back)");
                System.out.print("Enter variant name: ");
                name = scanner.nextLine();

                if (name.isEmpty()) {
                    break;
                }

                String error = Variant.validateName(product, name);
                if (error != null) {
                    Main.printError(error);
                    name = null;
                    continue;
                }
            }

            if (price == null) {
                stock = null;

                Main.clearScreen();
                Main.printTitleBox("Add variant");
                System.out.println("(Leave price blank to go back)");
                System.out.println("Enter variant name: " + name);
                System.out.print("Enter variant price: RM ");
                price = scanner.nextLine();

                if (price.isEmpty()) {
                    name = null;
                    continue;
                }

                String error = Variant.validatePrice(price);
                if (error != null) {
                    Main.printError(error);
                    price = null;
                    continue;
                }
            }

            if (stock == null) {
                Main.clearScreen();
                Main.printTitleBox("Add variant");
                System.out.println("(Leave stock blank to go back)");
                System.out.println("Enter variant name: " + name);
                System.out.println("Enter variant price: RM " + price);
                System.out.print("Enter variant stock: ");
                stock = scanner.nextLine();

                if (stock.isEmpty()) {
                    price = null;
                    continue;
                }

                String error = Variant.validateStock(stock);
                if (error != null) {
                    Main.printError(error);
                    stock = null;
                    continue;
                }
            }

            if (product.addVariant(name, Double.parseDouble(price), Integer.parseInt(stock))) {
                Main.clearScreen();
                System.out.println("Variant added successfully!");
                System.out.println("Press Enter to continue...");
                scanner.nextLine();
            }

            break;
        }

    }

    private void changeProductName() {

        String name = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change product name");
            System.out.println("Original name: " + product.getName());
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

            product.setName(name);
            product.updateDb();
            product.updateOrderItemProductName(name);

            Main.clearScreen();
            System.out.println("Product name changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private void changeProductDescription() {

        String description = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change product description");
            System.out.println("Original description: " + product.getDescription());
            System.out.println("(Leave description blank to go back)");
            System.out.print("Enter product description: ");
            description = scanner.nextLine();

            if (description.isEmpty()) {
                break;
            }

            String error = Product.validateDescription(description);
            if (error != null) {
                Main.printError(error);
                description = null;
                continue;
            }

            product.setDescription(description);
            product.updateDb();

            Main.clearScreen();
            System.out.println("Product description changed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            break;
        }

    }

    private void changeProductCategory() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Change product category");

            int i = 1;
            for (Category category : Category.getCategories()) {
                System.out.println("[" + i++ + "] " + category.getName());
            }
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*")) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= Category.getCategories().size()) {
                        Category category = Category.getCategories().get(choiceInt - 1);
                        String error = Product.validateCategory(category);
                        if (error != null) {
                            Main.printError(error);
                            continue;
                        }

                        product.setCategory(category);
                        product.updateDb();

                        Main.clearScreen();
                        System.out.println("Product category changed successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                        break;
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
