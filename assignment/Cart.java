package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;

public class Cart {
	private HashMap<Variant, Integer> items;

	public static int MAX_QUANTITY = 50;
	public static int MAX_ITEMS = 99;

	public Cart() {
		this.items = new HashMap<Variant, Integer>();
	}

	// getter
	public HashMap<Variant, Integer> getItems() {
		return items;
	}

	// method
	public Customer getCustomer() {
		for (User user : User.getUsers()) {
			if (user instanceof Customer && ((Customer) user).getCart().equals(this)) {
				return (Customer) user;
			}
		}

		return null;
	}

	public boolean adjustCartQuantities() {
		boolean adjusted = false;
		for (Variant variant : items.keySet()) {
			int quantity = items.get(variant);
			if (quantity > variant.getStock()) {
				adjusted = true;
				deductItem(variant, quantity - variant.getStock());
			}
		}

		return adjusted;
	}

	public String addItem(Variant variant, int quantity) {
		if (quantity < 0) {
			return "Quantity cannot be negative!";
		}

		if (quantity == 0) {
			return null;
		}

		if (items.containsKey(variant)) {
			int currentQuantity = items.get(variant);
			int newQuantity = currentQuantity + quantity;
			if (newQuantity > MAX_QUANTITY) {
				return "Adding this would exceed the max limit of " + MAX_QUANTITY + " items per variant!";
			}

			if (variant.getStock() < newQuantity) {
				return "Not enough stock!";
			}

			try (Connection conn = Main.getConnection();
					PreparedStatement stm = conn.prepareStatement(
							"UPDATE cart SET quantity = ? WHERE customer_id = ? AND variant_id = ?;");) {
				stm.setInt(1, newQuantity);
				stm.setInt(2, getCustomer().getId());
				stm.setInt(3, variant.getId());
				stm.executeUpdate();

				items.put(variant, newQuantity);
			} catch (SQLException e) {
				return "Update cart error! " + e.getMessage();
			}
		} else {
			if (items.size() >= MAX_ITEMS) {
				return "You have reached the maximum number of items in your cart!";
			}

			if (quantity > MAX_QUANTITY) {
				return "Quantity cannot be greater than " + MAX_QUANTITY + "!";
			}

			if (variant.getStock() < quantity) {
				return "Not enough stock!";
			}

			try (Connection conn = Main.getConnection();
					PreparedStatement stm = conn.prepareStatement(
							"INSERT INTO cart(customer_id, variant_id, quantity) VALUES (?, ?, ?);");) {
				stm.setInt(1, getCustomer().getId());
				stm.setInt(2, variant.getId());
				stm.setInt(3, quantity);
				stm.executeUpdate();

				items.put(variant, quantity);
			} catch (SQLException e) {
				return "Add cart error! " + e.getMessage();
			}
		}

		return null;
	}

	public void removeItem(Variant variant) {
		this.items.remove(variant);
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn
						.prepareStatement("DELETE FROM cart WHERE customer_id = ? AND variant_id = ?;");) {
			stm.setInt(1, getCustomer().getId());
			stm.setInt(2, variant.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Remove cart error! " + e.getMessage());
		}
	}

	public void deductItem(Variant variant, int quantity) {
		if (this.items.containsKey(variant)) {
			int currentQuantity = this.items.get(variant);
			if (currentQuantity <= quantity) {
				removeItem(variant);
			} else {
				updateItem(variant, currentQuantity - quantity);
			}
		}
	}

	public String updateItem(Variant variant, int quantity) {
		if (quantity < 0) {
			return "Quantity cannot be negative!";
		}

		if (quantity > MAX_QUANTITY) {
			return "Quantity cannot be greater than " + MAX_QUANTITY + "!";
		}

		if (quantity == 0) {
			removeItem(variant);
			return null;
		}

		if (variant.getStock() < quantity) {
			return "Not enough stock!";
		}

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE cart SET quantity = ? WHERE customer_id = ? AND variant_id = ?;");) {
			stm.setInt(1, quantity);
			stm.setInt(2, getCustomer().getId());
			stm.setInt(3, variant.getId());
			stm.executeUpdate();

			items.put(variant, quantity);
		} catch (SQLException e) {
			return "Update cart error! " + e.getMessage();
		}
		return null;
	}

	public void clearCart() {
		ArrayList<Variant> toRemove = new ArrayList<Variant>(items.keySet());
		for (Variant variant : toRemove) {
			removeItem(variant);
		}
	}

	public double calculateTotal() {
		double total = 0;
		for (Variant variant : items.keySet()) {
			total += variant.getPrice() * items.get(variant);
		}
		return total;
	}

	public double calculateShippingFee() {
		double totalShippingFee = 0;

		ArrayList<Store> stores = new ArrayList<Store>();
		for (Variant variant : items.keySet()) {
			Store store = variant.getProduct().getStore();
			if (!stores.contains(store)) {
				stores.add(store);
				totalShippingFee += 5.00;
			}
		}

		return totalShippingFee;
	}

	public Order checkout(Shipping shipping) {
		try (Connection conn = Main.getConnection();) {
			conn.setAutoCommit(false);
			int orderId;

			try (PreparedStatement stm = conn.prepareStatement(
					"INSERT INTO orders (shipping_fee, customer_id) VALUES (?, ?);", Statement.RETURN_GENERATED_KEYS);) {

				stm.setDouble(1, calculateShippingFee());
				stm.setInt(2, getCustomer().getId());
				stm.executeUpdate();
				try (ResultSet keys = stm.getGeneratedKeys()) {
					if (keys.next()) {
						orderId = keys.getInt(1);
					} else {
						throw new SQLException("Insert order failed, no ID returned.");
					}
				}
			}

			Order order = new Order(orderId, calculateShippingFee());
			this.getCustomer().getOrders().add(order);

			try (PreparedStatement stm2 = conn.prepareStatement(
					"INSERT INTO order_item (order_id, variant_id, product_id, store_id, variant_name, product_name, price, quantity, shipping_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);");) {
				for (Variant variant : items.keySet()) {
					Shipping tmpShipping = shipping.clone();

					stm2.setInt(1, orderId);
					stm2.setInt(2, variant.getId());
					stm2.setInt(3, variant.getProduct().getId());
					stm2.setInt(4, variant.getProduct().getStore().getId());
					stm2.setString(5, variant.getName());
					stm2.setString(6, variant.getProduct().getName());
					stm2.setDouble(7, variant.getPrice());
					stm2.setInt(8, items.get(variant));
					stm2.setInt(9, tmpShipping.getId());
					stm2.executeUpdate();

					order.addOrderItem(
							new OrderItem(variant.getPrice(), variant.getId(), variant.getProduct().getId(),
									variant.getProduct().getStore().getId(), variant.getName(),
									variant.getProduct().getName(), items.get(variant), tmpShipping));

					variant.setStock(variant.getStock() - items.get(variant));
					variant.updateDb();
				}
			}

			conn.commit();
			return order;

		} catch (SQLException e) {
			Main.printError("Add order error! " + e.getMessage());
			try (Connection conn2 = Main.getConnection();) {
				conn2.rollback();
			} catch (SQLException err) {
				Main.printError("Rollback error! " + err.getMessage());
			}
			return null;
		}
	}
}