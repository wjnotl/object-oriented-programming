package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class Product implements Nameable {
	private int id;
	private String name;
	private String description;
	private ArrayList<Variant> variants;
	private LocalDateTime createdAt;

	private static ArrayList<Product> products = new ArrayList<Product>();

	public static final int MAX_VARIANTS = 30;

	public Product() {
		this(0, "", "", new Category());
	}

	public Product(int id, String name, String description, Category category) {
		this(id, name, description, category, LocalDateTime.now());
	}

	public Product(int id, String name, String description, Category category, LocalDateTime createdAt) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.variants = new ArrayList<Variant>();
		this.createdAt = createdAt;
		setCategory(category);
		products.add(this);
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

	public String getDescription() {
		return description;
	}

	public ArrayList<Variant> getVariants() {
		variants.sort((v1, v2) -> v1.getName().compareTo(v2.getName()));
		return variants;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public static ArrayList<Product> getProducts() {
		return products;
	}

	// setters
	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	// methods
	public void updateOrderItemProductName(String productName) {
		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getProductId() == this.getId()) {
				orderItem.setProductName(productName);
				orderItem.updateDb();
			}
		}
	}

	public Store getStore() {
		for (Store store : Store.getStores()) {
			if (store.getProducts().contains(this)) {
				return store;
			}
		}
		return null;
	}

	public Category getCategory() {
		for (Category category : Category.getCategories()) {
			if (category.getProducts().contains(this)) {
				return category;
			}
		}
		return null;
	}

	public void setCategory(Category category) {
		Category originalCategory = getCategory();
		if (originalCategory != null) {
			originalCategory.removeProduct(this);
		}
		category.addProduct(this);
	}

	public int getTotalSold() {
		int totalSold = 0;
		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getShipping().getStatus() == "Delivered") {
				Variant variant = Variant.getVariantFromId(orderItem.getVariantId());
				if (variant != null && variant.getProduct().equals(this)) {
					totalSold += orderItem.getQuantity();
				}
			}
		}
		return totalSold;
	}

	public void deactivateFromWishlist() {
		for (User user : User.getUsers()) {
			if (user instanceof Customer) {
				if (((Customer) user).getWishlist().contains(this)) {
					((Customer) user).getWishlist().remove(this);
				}
			}
		}
	}

	public void deactivateFromOrders() {
		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getProductId() == this.getId()) {
				orderItem.setProductId(0);
				orderItem.updateDb();
			}
		}
	}

	public void addVariant(Variant variant) {
		variants.add(variant);
	}

	public boolean addVariant(String name, double price, int stock) {
		if (this.variants.size() >= MAX_VARIANTS) {
			Main.printError("This product has reached the maximum number of variants!");
			return false;
		} else {
			try (Connection conn = Main.getConnection();
					PreparedStatement stm = conn.prepareStatement(
							"INSERT INTO variant (name, price, stock, product_id) VALUES (?, ?, ?, ?);",
							Statement.RETURN_GENERATED_KEYS);) {
				stm.setString(1, name);
				stm.setDouble(2, price);
				stm.setInt(3, stock);
				stm.setInt(4, this.id);
				stm.executeUpdate();

				try (ResultSet keys = stm.getGeneratedKeys()) {
					if (keys.next()) {
						this.variants.add(new Variant(keys.getInt(1), name, price, stock));
						return true;
					} else {
						throw new SQLException("Insert failed, no ID returned.");
					}
				}
			} catch (SQLException e) {
				Main.printError("Add variant error! " + e.getMessage());
				return false;
			}
		}
	}

	public void removeVariant(Variant variant) {
		variant.deactivateFromCart();
		variant.deactivateFromOrders();

		this.variants.remove(variant);
		Variant.getVariants().remove(variant);

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"DELETE FROM variant WHERE id = ?;");) {
			stm.setInt(1, variant.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Remove variant error! " + e.getMessage());
		}
	}

	public double getMinPriceVariant() {
		double minPriceVariant = 0;
		for (Variant variant : variants) {
			if (minPriceVariant == 0 || variant.getPrice() < minPriceVariant) {
				minPriceVariant = variant.getPrice();
			}
		}
		return minPriceVariant;
	}

	public double getMaxPriceVariant() {
		double maxPriceVariant = 0;
		for (Variant variant : variants) {
			if (maxPriceVariant == 0 || variant.getPrice() > maxPriceVariant) {
				maxPriceVariant = variant.getPrice();
			}
		}
		return maxPriceVariant;
	}

	public static ArrayList<Product> getBrowsableProduct() {
		ArrayList<Product> productsWithVariants = new ArrayList<>();

		for (Product product : products) {
			if (product.getVariants().size() > 0 && product.getStore() != null && product.getStore().getSeller() != null && !product.getStore().getSeller().getIsBanned()) {
				productsWithVariants.add(product);
			}
		}

		return productsWithVariants;
	}

	public static Product getProductFromId(int id) {
		for (Product product : products) {
			if (product.getId() == id) {
				return product;
			}
		}
		return null;
	}

	public static ArrayList<Product> searchByName(String keyword) {
		ArrayList<Product> results = new ArrayList<>();
		for (Product product : getBrowsableProduct()) {
			if (product.getName().toLowerCase().contains(keyword.toLowerCase())) {
				results.add(product);
			}
		}
		return results;
	}

	public static void sortByName(boolean ascending, ArrayList<Product> productResults) {
		if (ascending) {
			productResults.sort((p1, p2) -> p1.getName().compareTo(p2.getName()));
		} else {
			productResults.sort((p1, p2) -> p2.getName().compareTo(p1.getName()));
		}
	}

	public static void sortByPrice(boolean ascending, ArrayList<Product> productResults) {
		if (ascending) {
			productResults.sort((p1, p2) -> Double.compare(p1.getMinPriceVariant(), p2.getMinPriceVariant()));
		} else {
			productResults.sort((p1, p2) -> Double.compare(p2.getMaxPriceVariant(), p1.getMaxPriceVariant()));
		}
	}

	public static void sortByCategory(boolean ascending, ArrayList<Product> productResults) {
		if (ascending) {
			productResults.sort((p1, p2) -> p1.getCategory().getName().compareTo(p2.getCategory().getName()));
		} else {
			productResults.sort((p1, p2) -> p2.getCategory().getName().compareTo(p1.getCategory().getName()));
		}
	}

	public static void sortBySold(boolean ascending, ArrayList<Product> productResults) {
		if (ascending) {
			productResults.sort((p1, p2) -> p1.getTotalSold() - p2.getTotalSold());
		} else {
			productResults.sort((p1, p2) -> p2.getTotalSold() - p1.getTotalSold());
		}
	}

	public static void sortByTime(boolean ascending, ArrayList<Product> productResults) {
		if (ascending) {
			productResults.sort((p1, p2) -> p1.getCreatedAt().compareTo(p2.getCreatedAt()));
		} else {
			productResults.sort((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()));
		}
	}

	public static void filterByCategory(Category category, ArrayList<Product> productResults) {
		for (int i = 0; i < productResults.size(); i++) {
			if (!productResults.get(i).getCategory().equals(category)) {
				productResults.remove(i);
				i--;
			}
		}
	}

	public static String validateName(String name) {
		if (name.length() > 60) {
			return "Product name must be at most 60 characters long!";
		} else {
			for (Product product : Product.getProducts()) {
				if (product.getName().equals(name)) {
					return "Product name already exists!";
				}
			}
		}
		return null;
	}

	public static String validateDescription(String description) {
		if (description.length() > 1000) {
			return "Product description must be at most 1000 characters long!";
		}

		return null;
	}

	public static String validateCategory(Category category) {
		if (Category.getCategoryFromName(category.getName()) == null) {
			return "Invalid category!";
		}

		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE product SET name = ?, description = ?, category_id = ? WHERE id = ?");) {
			stm.setString(1, name);
			stm.setString(2, description);
			if (getCategory() == null) {
				throw new SQLException("Cannot update product without category!");
			}
			stm.setInt(3, getCategory().getId());
			stm.setInt(4, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update product error! " + e.getMessage());
		}
	}

	public String toString() {
		return String.format("%-35s | %-15s | %13s - %-13s | %10s |", getName(35), getCategory().getName(15),
				String.format("RM %.2f", getMinPriceVariant()), String.format("RM %.2f", getMaxPriceVariant()),
				getTotalSold());
	}
}