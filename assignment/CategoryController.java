package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class CategoryController {
    private static Scanner scanner = new Scanner(System.in);
    private Category category;

    public CategoryController(Category category) {
        this.category = category;
    }

    public static void manageCategory() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Manage category");

            int i = 1;
            for (Category category : Category.getCategories()) {
                System.out.println(i++ + ". " + category.getName());
            }
            if (Category.getCategories().size() == 2) {
                System.out.println("\n[2] Delete category");
            } else if (Category.getCategories().size() > 2) {
                System.out.println("\n[2 - " + Category.getCategories().size() + "] Delete category");
            }

            System.out.println("\n[A] Add category");
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("a")) {
                CategoryController.addCategory();
            } else if (choice.equals("b")) {
                break;
            } else if (choice.matches("[1-9]\\d*") && Category.getCategories().size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= Category.getCategories().size()) {
                        new CategoryController(Category.getCategories().get(choiceInt - 1)).deleteCategory();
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

    private static void addCategory() {

        String name = null;

        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Add category");
            System.out.println("(Leave name blank to go back)");
            System.out.print("Enter category name: ");
            name = scanner.nextLine();

            if (name.isEmpty()) {
                break;
            }

            String error = Category.validateName(name);
            if (error != null) {
                Main.printError(error);
                continue;
            }

            try (Connection conn = Main.getConnection();
                    PreparedStatement stm = conn.prepareStatement("INSERT INTO category (name) VALUES (?);",
                            Statement.RETURN_GENERATED_KEYS);) {
                stm.setString(1, name);
                stm.executeUpdate();

                try (ResultSet keys = stm.getGeneratedKeys()) {
                    if (keys.next()) {
                        new Category(keys.getInt(1), name);
                        Main.clearScreen();
                        System.out.println("Category added successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                        return;
                    } else {
                        throw new SQLException("Insert failed, no ID returned.");
                    }
                }
            } catch (SQLException e) {
                Main.printError("Add category error! " + e.getMessage());
                return;
            }
        }
    }

    public void deleteCategory() {
        if (!Main.showConfirmMessage("Are you sure you want to delete \"" + category.getName() + "\"?")) {
            return;
        }

        if (category.equals(Category.getCategoryFromName("Others"))) {
            Main.printError("Cannot delete category \"Others\"!");
        } else {
            category.removeCategory();
            Main.clearScreen();
            System.out.println("Category \"" + category.getName() + "\" removed successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }

    }
}
