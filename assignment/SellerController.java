package assignment;

public class SellerController extends UserController {
    private Seller seller;

    public SellerController(Seller seller) {
        super(seller);
        this.seller = seller;
    }

    public void showMenu() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Welcome, " + seller.getUsername());
            System.out.println("[1] My stores");
            System.out.println("[2] Withdraw balance");
            System.out.println("[3] Account settings");
            System.out.println("[L] Logout");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                viewStores();
            } else if (choice.equals("2")) {
                new WithdrawalController(seller.getCustomWallet()).startWithdrawal();
            } else if (choice.equals("3")) {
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

    private void viewStores() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("My stores");

            int i = 1;
            if (seller.getStores().size() == 0) {
                System.out.println("You have no stores.\n");
            } else {
                for (Store store : seller.getStores()) {
                    System.out.println(i++ + ". " + store.getName());
                }
                if (seller.getStores().size() == 1) {
                    System.out.println("\n[1] View store details");
                } else {
                    System.out.println("\n[1 - " + seller.getStores().size() + "] View store details");
                }
            }

            System.out.println("[A] Add store");
            System.out.println("[B] Back");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("a")) {
                addStore();
            } else if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && seller.getStores().size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= seller.getStores().size()) {
                        new StoreController(seller.getStores().get(choiceInt - 1)).showMenu();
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

    private void addStore() {

        String name = null;
        String description = null;

        while (true) {
            if (name == null) {
                description = null;

                Main.clearScreen();
                Main.printTitleBox("Add store");
                System.out.println("(Leave name blank to go back)");
                System.out.print("Enter store name: ");
                name = scanner.nextLine();

                if (name.isEmpty()) {
                    break;
                }

                String error = Store.validateStoreName(name);
                if (error != null) {
                    Main.printError(error);
                    name = null;
                    continue;
                }
            }

            if (description == null) {
                Main.clearScreen();
                Main.printTitleBox("Add store");
                System.out.println("(Leave description blank to go back)");
                System.out.println("Enter store name: " + name);
                System.out.print("Enter store description: ");
                description = scanner.nextLine();

                if (description.isEmpty()) {
                    name = null;
                    continue;
                }

                String error = Store.validateStoreDescription(description);
                if (error != null) {
                    Main.printError(error);
                    description = null;
                    continue;
                }
            }

            Store store = seller.addStore(name, description);
            if (store == null) {
                return;
            }

            Main.clearScreen();
            System.out.println("Store added successfully!");
            System.out.println("Press enter to proceed...");
            scanner.nextLine();
            new StoreController(store).showMenu();
            break;
        }

    }
}
