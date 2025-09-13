package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AdminController extends UserController {
    private Admin admin;

    public AdminController(Admin admin) {
        super(admin);
        this.admin = admin;
    }

    public void showMenu() {

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Welcome, " + admin.getUsername());
            System.out.println("[1] Manage user bans");
            System.out.println("[2] Add admin");
            System.out.println("[3] Add delivery vendor");
            System.out.println("[4] Manage category");
            System.out.println("[5] Account settings");
            System.out.println("[L] Logout");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                manageUserBans();
            } else if (choice.equals("2")) {
                addAdmin();
            } else if (choice.equals("3")) {
                addDeliveryVendor();
            } else if (choice.equals("4")) {
                CategoryController.manageCategory();
            } else if (choice.equals("5")) {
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

    private void manageUserBans() {
        ArrayList<User> users = new ArrayList<User>();
        for (User user : User.getUsers()) {
            if (user instanceof Customer || user instanceof Seller) {
                users.add(user);
            }
        }
        int page = 1;
        int totalPages = PaginationHelper.getTotalPages(10, users.size());
        ArrayList<User> paginatedUsers = new ArrayList<User>();

        String search = "";
        String filterType = null;
        boolean changed = false;

        while (true) {
            if (changed) {
                changed = false;

                if (search.length() > 0) {
                    users = User.searchByUsername(search);
                } else {
                    users = new ArrayList<User>();
                    for (User user : User.getUsers()) {
                        if (user instanceof Customer || user instanceof Seller) {
                            users.add(user);
                        }
                    }
                }

                ArrayList<User> searchUsers = new ArrayList<User>(users);
                for (User user : searchUsers) {
                    if (filterType != null) {
                        if (filterType.equals("Customer")) {
                            if (!(user instanceof Customer)) {
                                users.remove(user);
                            }
                        } else if (filterType.equals("Seller")) {
                            if (!(user instanceof Seller)) {
                                users.remove(user);
                            }
                        }
                    }
                }

                totalPages = PaginationHelper.getTotalPages(10, users.size());
                page = 1;
            }

            Main.clearScreen();
            if (search.length() > 0) {
                Main.printTitleBox("Username search results for \"" + search + "\"");
            } else {
                Main.printTitleBox("Manage User Bans");
            }

            if (users.size() == 0) {
                System.out.println("No users found!");
                System.out.println("\n\nBrowse:");
                System.out.println("[U] Username search");
                System.out.println("[T] Filter user types");
            } else {
                paginatedUsers = PaginationHelper.getPaginatedItems(page, 10, users);
                System.out.println("User List (Page " + page + " of " + totalPages + ")");

                System.out.println("=".repeat(71));
                System.out.printf("| %-3s | %-30s | %-8s | %-6s | %-8s |\n", "NO.", "USERNAME", "TYPE", "GENDER",
                        "STATUS");
                System.out.println("=".repeat(71));

                for (int i = 0; i < paginatedUsers.size(); i++) {
                    System.out.printf("| %-3s | %s\n", i + 1 + ".", paginatedUsers.get(i));
                }
                System.out.println("=".repeat(71));

                System.out.println("\n\nBrowse:");
                if (paginatedUsers.size() == 1) {
                    System.out.println("[1] Ban/Unban user");
                } else {
                    System.out.println("[1 - " + paginatedUsers.size() + "] Ban/Unban user");
                }
                System.out.println("[U] Username search");
                System.out.println("[T] Filter user types");

                System.out.println("\nNavigation:");
                System.out.println("[P] Previous Page       [N] Next Page");
                System.out.println("[F] First Page          [L] Last Page");
            }

            System.out.println("\n[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("p") && users.size() > 0) {
                if (page > 1) {
                    page--;
                } else {
                    Main.printError("You are already on the first page!");
                }
            } else if (choice.equalsIgnoreCase("n") && users.size() > 0) {
                if (page < totalPages) {
                    page++;
                } else {
                    Main.printError("You are already on the last page!");
                }
            } else if (choice.equalsIgnoreCase("f") && users.size() > 0) {
                page = 1;
            } else if (choice.equalsIgnoreCase("l") && users.size() > 0) {
                page = totalPages;
            } else if (choice.equalsIgnoreCase("u")) {
                search = enterUsername();
                changed = true;
            } else if (choice.equalsIgnoreCase("t")) {
                filterType = chooseFilterType();
                changed = true;
            } else if (choice.matches("[1-9]\\d*") && users.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= paginatedUsers.size()) {
                        User user = paginatedUsers.get(choiceInt - 1);
                        if (user instanceof Customer || user instanceof Seller) {
                            if (user.getIsBanned()) {
                                if (user instanceof Customer) {
                                    new CustomerController((Customer) user).unbanAccount();
                                } else if (user instanceof Seller) {
                                    new SellerController((Seller) user).unbanAccount();
                                }
                            } else {
                                if (user instanceof Customer) {
                                    new CustomerController((Customer) user).banAccount();
                                } else if (user instanceof Seller) {
                                    new SellerController((Seller) user).banAccount();
                                }
                            }
                        } else {
                            Main.printError("Invalid choice!");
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

    private String enterUsername() {
        Main.clearScreen();
        Main.printTitleBox("Username search");
        System.out.println("(Leave username blank to browse all users)");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        return username;
    }

    private String chooseFilterType() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Filter user types");
            System.out.println("[1] Customer");
            System.out.println("[2] Seller");
            System.out.println("[C] Clear filter");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                return "Customer";
            } else if (choice.equals("2")) {
                return "Seller";
            } else if (choice.equalsIgnoreCase("c")) {
                return null;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private void addAdmin() {

        String username = null;
        String genderInput = null;
        char gender = '\u0000';
        String password = null;
        String confirmPassword = null;

        while (true) {
            if (username == null) {
                gender = '\u0000';

                Main.clearScreen();
                Main.printTitleBox("Add admin");
                System.out.println("(Leave username blank to go back)");
                System.out.print("Enter username: ");
                username = scanner.nextLine();

                if (username.isEmpty()) {
                    break;
                }

                String error = User.validateUserName(username);
                if (error != null) {
                    Main.printError(error);
                    username = null;
                    continue;
                }
            }

            if (gender == '\u0000') {
                password = null;

                Main.clearScreen();
                Main.printTitleBox("Add admin");
                System.out.println("(Leave gender blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.print("Enter gender (M/F): ");
                genderInput = scanner.nextLine();

                if (genderInput.isEmpty()) {
                    username = null;
                    continue;
                }

                gender = Character.toUpperCase(genderInput.charAt(0));
                String error = User.validateGender(gender);
                if (error != null) {
                    Main.printError(error);
                    gender = '\u0000';
                    continue;
                }
            }

            if (password == null) {
                confirmPassword = null;

                Main.clearScreen();
                Main.printTitleBox("Add admin");
                System.out.println("(Leave password blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.println("Enter gender (M/F): " + genderInput);
                System.out.print("Enter password: ");
                password = scanner.nextLine();

                if (password.isEmpty()) {
                    gender = '\u0000';
                    continue;
                }

                String error = User.validatePassword(password);
                if (error != null) {
                    Main.printError(error);
                    password = null;
                    continue;
                }
            }

            if (confirmPassword == null) {
                Main.clearScreen();
                Main.printTitleBox("Add admin");
                System.out.println("(Leave password blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.println("Enter gender (M/F): " + genderInput);
                System.out.println("Enter password: " + password);
                System.out.print("Enter password again: ");
                confirmPassword = scanner.nextLine();

                if (confirmPassword.isEmpty()) {
                    password = null;
                    continue;
                }

                String error = User.validateConfirmPassword(confirmPassword, password);
                if (error != null) {
                    Main.printError(error);
                    confirmPassword = null;
                    continue;
                }
            }

            String passwordHash = User.toSha256(password);
            try (Connection conn = Main.getConnection();
                    PreparedStatement stm = conn.prepareStatement(
                            "INSERT INTO user (username, password_hash, gender, user_type) VALUES (?, ?, ?, 'adm')",
                            Statement.RETURN_GENERATED_KEYS);) {
                stm.setString(1, username);
                stm.setString(2, passwordHash);
                stm.setString(3, Character.toString(gender));
                stm.executeUpdate();

                try (ResultSet keys = stm.getGeneratedKeys()) {
                    if (keys.next()) {
                        new Admin(keys.getInt(1), username, passwordHash, gender);
                        Main.clearScreen();
                        System.out.println("Admin added successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                        return;
                    } else {
                        throw new SQLException("Insert failed, no ID returned.");
                    }
                }

            } catch (SQLException e) {
                Main.printError("Add admin error! " + e.getMessage());
                return;
            }
        }
    }

    private void addDeliveryVendor() {
        String username = null;
        String name = null;
        String password = null;
        String confirmPassword = null;

        while (true) {
            if (username == null) {
                name = null;

                Main.clearScreen();
                Main.printTitleBox("Add delivery vendor");
                System.out.println("(Leave username blank to go back)");
                System.out.print("Enter username: ");
                username = scanner.nextLine();

                if (username.isEmpty()) {
                    break;
                }

                String error = User.validateUserName(username);
                if (error != null) {
                    Main.printError(error);
                    username = null;
                    continue;
                }
            }

            if (name == null) {
                password = null;

                Main.clearScreen();
                Main.printTitleBox("Add delivery vendor");
                System.out.println("(Leave company name blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.print("Enter company name: ");
                name = scanner.nextLine();

                if (name.isEmpty()) {
                    username = null;
                    continue;
                }

                String error = DeliveryVendor.validateCompanyName(name);
                if (error != null) {
                    Main.printError(error);
                    name = null;
                    continue;
                }
            }

            if (password == null) {
                confirmPassword = null;

                Main.clearScreen();
                Main.printTitleBox("Add delivery vendor");
                System.out.println("(Leave password blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.println("Enter company name: " + name);
                System.out.print("Enter password: ");
                password = scanner.nextLine();

                if (password.isEmpty()) {
                    name = null;
                    continue;
                }

                String error = User.validatePassword(password);
                if (error != null) {
                    Main.printError(error);
                    password = null;
                    continue;
                }
            }

            if (confirmPassword == null) {
                Main.clearScreen();
                Main.printTitleBox("Add delivery vendor");
                System.out.println("(Leave password blank to go back)");
                System.out.println("Enter username: " + username);
                System.out.println("Enter company name: " + name);
                System.out.println("Enter password: " + password);
                System.out.print("Enter password again: ");
                confirmPassword = scanner.nextLine();

                if (confirmPassword.isEmpty()) {
                    password = null;
                    continue;
                }

                String error = User.validateConfirmPassword(confirmPassword, password);
                if (error != null) {
                    Main.printError(error);
                    confirmPassword = null;
                    continue;
                }
            }

            String passwordHash = User.toSha256(password);
            try (Connection conn = Main.getConnection();
                    PreparedStatement stm = conn.prepareStatement(
                            "INSERT INTO user (username, password_hash, gender, user_type, company_name) VALUES (?, ?, '-', 'del', ?)",
                            Statement.RETURN_GENERATED_KEYS);) {
                stm.setString(1, username);
                stm.setString(2, passwordHash);
                stm.setString(3, name);
                stm.executeUpdate();

                try (ResultSet keys = stm.getGeneratedKeys()) {
                    if (keys.next()) {
                        new DeliveryVendor(keys.getInt(1), username, passwordHash, '-', name);
                        Main.clearScreen();
                        System.out.println("Delivery vendor added successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                        return;
                    } else {
                        throw new SQLException("Insert failed, no ID returned.");
                    }
                }

            } catch (SQLException e) {
                Main.printError("Add delivery vendor error! " + e.getMessage());
                return;
            }
        }
    }
}
