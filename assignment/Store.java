package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public class Store {
	private int id;
	private String name;
	private String description;
	private ArrayList<Product> products;

	private static ArrayList<Store> stores = new ArrayList<Store>();

	public Store() {
		this(0, "", "");
	}

	public Store(int id, String name, String description) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.products = new ArrayList<Product>();
		stores.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public ArrayList<Product> getProducts() {
		return products;
	}

	public static ArrayList<Store> getStores() {
		return stores;
	}

	// setters
	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	// methods
	public Seller getSeller() {
		for (User user : User.getUsers()) {
			if (user instanceof Seller && ((Seller) user).getStores().contains(this)) {
				return (Seller) user;
			}
		}
		return null;
	}

	public ArrayList<Product> getProductsWithVariants() {
		ArrayList<Product> productsWithVariants = new ArrayList<>();

		for (Product product : products) {
			if (product.getVariants().size() > 0) {
				productsWithVariants.add(product);
			}
		}

		return productsWithVariants;
	}

	public ArrayList<OrderItem> getOrderItems() {
		ArrayList<OrderItem> storeOrderItems = new ArrayList<OrderItem>();

		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getOrder() != null && orderItem.getOrder().getPayment() != null) {
				Store store = Store.getStoreFromId(orderItem.getStoreId());
				if (store != null && store.equals(this)) {
					storeOrderItems.add(orderItem);
				}
			}
		}

		return storeOrderItems;
	}

	public void addProduct(Product product) {
		products.add(product);
	}

	public Product addProduct(String name, String description, Category category) {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"INSERT INTO product (name, description, category_id, store_id) VALUES (?, ?, ?, ?);",
						Statement.RETURN_GENERATED_KEYS);) {
			stm.setString(1, name);
			stm.setString(2, description);
			stm.setInt(3, category.getId());
			stm.setInt(4, this.id);
			stm.executeUpdate();

			try (ResultSet keys = stm.getGeneratedKeys()) {
				if (keys.next()) {
					Product product = new Product(keys.getInt(1), name, description, category);
					this.products.add(product);
					return product;
				} else {
					throw new SQLException("Insert failed, no ID returned.");
				}
			}
		} catch (SQLException e) {
			Main.printError("Add product error! " + e.getMessage());
			return null;
		}
	}

	public void removeProduct(Product product) {
		product.deactivateFromWishlist();
		product.deactivateFromOrders();

		ArrayList<Variant> toRemove = new ArrayList<Variant>(product.getVariants());
		for (Variant variant : toRemove) {
			product.removeVariant(variant);
		}

		if (product.getCategory() != null) {
			product.getCategory().getProducts().remove(product);
		}

		this.products.remove(product);
		Product.getProducts().remove(product);

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"DELETE FROM product WHERE id = ?;");) {
			stm.setInt(1, product.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Remove product error! " + e.getMessage());
		}
	}

	public String getReport(int monthsAgoStart, int durationMonths) {
		boolean isAllTime = durationMonths == 0 && monthsAgoStart == 0;

		YearMonth endMonth = YearMonth.now().minusMonths(monthsAgoStart);
		YearMonth startMonth = endMonth.minusMonths(durationMonths - 1);

		double totalRevenue = 0;
		int totalUnits = 0;
		HashMap<String, Integer> unitsSoldMap = new HashMap<String, Integer>();

		for (OrderItem orderItem : getOrderItems()) {
			if (orderItem.getShipping().getStatus().equals("Delivered")) {
				if (!isAllTime) {
					YearMonth orderMonth = YearMonth.from(orderItem.getOrder().getCreatedAt());
					if (orderMonth.isBefore(startMonth) || orderMonth.isAfter(endMonth)) {
						continue;
					}
				}

				String productName = orderItem.getProductName();
				if (unitsSoldMap.containsKey(productName)) {
					unitsSoldMap.put(orderItem.getProductName(),
							unitsSoldMap.get(productName) + orderItem.getQuantity());
				} else {
					unitsSoldMap.put(productName, orderItem.getQuantity());
				}

				totalUnits += orderItem.getQuantity();
				totalRevenue += orderItem.calculateTotal();

			}
		}

		ArrayList<String> products = new ArrayList<String>(unitsSoldMap.keySet());

		// top selling products
		products.sort((p1, p2) -> unitsSoldMap.get(p2).compareTo(unitsSoldMap.get(p1)));
		ArrayList<String> top3Products = new ArrayList<String>(products.subList(0, Math.min(3, products.size())));

		// lowest selling products
		products.sort((p1, p2) -> unitsSoldMap.get(p1).compareTo(unitsSoldMap.get(p2)));
		ArrayList<String> bottom3Products = new ArrayList<String>(products.subList(0, Math.min(3, products.size())));

		for (int i = 0; i < bottom3Products.size(); i++) {
			if (top3Products.contains(bottom3Products.get(i))) {
				bottom3Products.remove(i);
				i--;
			}
		}

		String title = "Sales Report: ";

		if (isAllTime) {
			title += "All Time";
		} else {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
			title += startMonth.format(formatter);
			if (!startMonth.equals(endMonth)) {
				title += " - " + endMonth.format(formatter);
			}
		}

		String report = "=".repeat(title.length() + 6);
		report += "\n   " + title + "   \n";
		report += "=".repeat(title.length() + 6) + "\n\n";

		report += "Total Revenue: RM " + String.format("%.2f", totalRevenue) + "\n";
		report += "Total Units: " + totalUnits + "\n";
		report += "\n\n";

		if (top3Products.size() == 0) {
			report += "No products sold!\n";
		} else {
			report += "Top Selling Products:\n";
			for (int i = 0; i < top3Products.size(); i++) {
				report += String.format("%d. %s - (%d units)\n", i + 1, top3Products.get(i),
						unitsSoldMap.get(top3Products.get(i)));
			}

			if (bottom3Products.size() > 0) {
				report += "\n\nLowest Selling Products:\n";
				for (int i = 0; i < bottom3Products.size(); i++) {
					report += String.format("%d. %s - (%d units)\n", i + 1, bottom3Products.get(i),
							unitsSoldMap.get(bottom3Products.get(i)));
				}
			}
		}

		return report;
	}

	public static Store getStoreFromName(String name) {
		for (Store store : stores) {
			if (store.name.equals(name)) {
				return store;
			}
		}
		return null;
	}

	public static String validateStoreName(String name) {
		if (name.length() > 100) {
			return "Store name must be at most 100 characters long!";
		} else if (getStoreFromName(name) != null) {
			return "Store name already exists!";
		} else {
			return null;
		}
	}

	public static String validateStoreDescription(String description) {
		if (description.length() > 1000) {
			return "Store description must be at most 1000 characters long!";
		} else {
			return null;
		}
	}

	public static Store getStoreFromId(int id) {
		for (Store store : stores) {
			if (store.id == id) {
				return store;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE store SET name = ?, description = ?, seller_id = ? WHERE id = ?");) {
			stm.setString(1, name);
			stm.setString(2, description);
			if (getSeller() == null) {
				throw new SQLException("Cannot update store without seller!");
			}
			stm.setInt(3, getSeller().getId());
			stm.setInt(4, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update store error! " + e.getMessage());
		}
	}
}