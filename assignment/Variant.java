package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Variant implements Nameable {
	private int id;
	private String name;
	private double price;
	private int stock;

	private static ArrayList<Variant> variants = new ArrayList<Variant>();

	public Variant() {
		this(0, "", 0, 0);
	}

	public Variant(int id, String name, double price, int stock) {
		this.id = id;
		this.name = name;
		this.price = price;
		this.stock = stock;

		variants.add(this);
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

	public double getPrice() {
		return price;
	}

	public int getStock() {
		return stock;
	}

	public static ArrayList<Variant> getVariants() {
		return variants;
	}

	// setters
	public void setName(String name) {
		this.name = name;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public void setStock(int stock) {
		this.stock = stock;
	}

	// methods
	public void updateOrderItemVariantName(String variantName) {
		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getVariantId() == this.getId()) {
				orderItem.setVariantName(variantName);
				orderItem.updateDb();
			}
		}
	}

	public Product getProduct() {
		for (Product product : Product.getProducts()) {
			if (product.getVariants().contains(this)) {
				return product;
			}
		}

		return null;
	}

	public void deactivateFromCart() {
		for (User user : User.getUsers()) {
			if (user instanceof Customer) {
				if (((Customer) user).getCart().getItems().containsKey(this)) {
					((Customer) user).getCart().removeItem(this);
				}
			}
		}
	}

	public void deactivateFromOrders() {
		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getVariantId() == this.getId()) {
				if (orderItem.getShipping().getStatus().equals("Preparing")) {
					orderItem.cancelOrderItem();
				} else if (orderItem.getShipping().getStatus().equals("Unprepared")) {
					orderItem.cancelOrderItem();
					orderItem.getOrder().cancelOrder();
				}
			}
		}
	}

	public static String validateName(Product product, String name) {
		if (name.length() > 30) {
			return "Variant name must be at most 30 characters long!";
		} else {
			for (Variant variant : product.getVariants()) {
				if (variant.getName().equals(name)) {
					return "Variant name already exists!";
				}
			}
		}
		return null;
	}

	public static String validatePrice(String price) {
		double priceDouble = 0;
		if (!price.matches("[0-9]+\\.[0-9]{2}")) {
			return "Invalid price format!\nUse xx.xx format (e.g. RM 100.00)";
		}

		try {
			priceDouble = Double.parseDouble(price);
		} catch (NumberFormatException e) {
			return "Amount too large! Please enter a lower amount.";
		}

		if (priceDouble <= 0) {
			return "Variant price must be greater than zero!";
		} else if (priceDouble >= 10000) {
			return "Variant price must be less than RM 10000!";
		}

		return null;
	}

	public static String validateStock(String stock) {
		int stockInt = 0;
		try {
			stockInt = Integer.parseInt(stock);
		} catch (NumberFormatException e) {
			return "Invalid stock format!\nUse integers only (e.g. 100)";
		}

		if (stockInt < 0) {
			return "Stock cannot be negative!";
		}

		return null;
	}

	public static Variant getVariantFromId(int id) {
		for (Variant variant : variants) {
			if (variant.id == id) {
				return variant;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE variant SET name = ?, price = ?, stock = ? WHERE id = ?");) {
			stm.setString(1, name);
			stm.setDouble(2, price);
			stm.setInt(3, stock);
			stm.setInt(4, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update variant error! " + e.getMessage());
		}
	}

	public String toString() {
		return String.format("%-20s | %-13s | %-10s |", getName(20), String.format("RM %.2f", price), stock);
	}
}