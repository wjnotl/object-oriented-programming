package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

public class Category implements Nameable {
	private int id;
	private String name;
	private ArrayList<Product> products;
	private static ArrayList<Category> categories = new ArrayList<Category>();

	public Category() {
		this(0, "");
	}

	public Category(int id, String name) {
		this.id = id;
		this.name = name;
		this.products = new ArrayList<Product>();
		categories.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getName(int maxLength) {
		return name.length() > maxLength ? name.substring(0, maxLength - 3) + "..." : name;
	}

	public ArrayList<Product> getProducts() {
		return products;
	}

	public static ArrayList<Category> getCategories() {
		return categories;
	}

	// methods
	public void addProduct(Product product) {
		this.products.add(product);
	}

	public void removeProduct(Product product) {
		this.products.remove(product);
	}

	public static String validateName(String name) {
		if (name.length() > 60) {
			return "Category name must be at most 60 characters long!";
		} else if (getCategoryFromName(name) != null) {
			return "Category name already exists!";
		}

		return null;
	}

	public void removeCategory() {
		categories.remove(this);
		for (Product product : this.getProducts()) {
			Category category = Category.getCategoryFromName("Others");
			if (category != null) {
				product.setCategory(category);
				product.updateDb();
			}
		}

		try (Connection conn = Main.getConnection();) {
			try (PreparedStatement stm = conn.prepareStatement(
					"UPDATE product SET category_id = NULL WHERE category_id = ?;");) {
				stm.setInt(1, this.id);
				stm.executeUpdate();
			}

			try (PreparedStatement stm = conn.prepareStatement(
					"DELETE FROM category WHERE id = ?;");) {
				stm.setInt(1, this.id);
				stm.executeUpdate();
			}
		} catch (SQLException e) {
			Main.printError("Remove category error! " + e.getMessage());
		}
	}

	public static Category getCategoryFromName(String name) {
		for (Category category : categories) {
			if (category.name.equals(name)) {
				return category;
			}
		}
		return null;
	}

	public static Category getCategoryFromId(int id) {
		for (Category category : categories) {
			if (category.id == id) {
				return category;
			}
		}
		return null;
	}

	public boolean equals(Object o) {
		return o instanceof Category && ((Category) o).name.equals(this.name);
	}
}