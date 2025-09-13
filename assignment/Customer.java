package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class Customer extends User {
	private Cart cart;
	private ArrayList<Product> wishlist;
	private ArrayList<Order> orders;
	private CustomWallet customWallet;

	public Customer() {
		this(0, "", "", '\u0000');
	}

	public Customer(int id, String username, String passwordHash, char gender) {
		this(id, username, passwordHash, gender, null, null);
	}

	public Customer(int id, String username, String passwordHash, char gender, LocalDateTime banExpiry, String banReason) {
		super(id, username, passwordHash, gender, banExpiry, banReason);
		this.cart = new Cart();
		this.wishlist = new ArrayList<Product>();
		this.orders = new ArrayList<Order>();
	}

	// getters
	public Cart getCart() {
		return cart;
	}

	public ArrayList<Product> getWishlist() {
		return wishlist;
	}

	public ArrayList<Order> getOrders() {
		return orders;
	}

	public CustomWallet getCustomWallet() {
		return customWallet;
	}

	// setters
	public void setCustomWallet(CustomWallet customWallet) {
		this.customWallet = customWallet;
	}

	// methods
	public ArrayList<OrderItem> getOrderItems() {
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        for (Order order : getOrders()) {
            if (order.getPayment() != null) {
                orderItems.addAll(order.getOrderItems());
            }
        }

		return orderItems;
	}

	public boolean addProductToWishlist(Product product) {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"INSERT INTO wishlist (customer_id, product_id) VALUES (?, ?);");) {
			stm.setInt(1, super.getId());
			stm.setInt(2, product.getId());
			stm.executeUpdate();

			wishlist.add(product);
			return true;
		} catch (SQLException e) {
			Main.printError("Add wishlist error! " + e.getMessage());
			return false;
		}
	}

	public boolean removeProductFromWishlist(Product product) {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"DELETE FROM wishlist WHERE customer_id = ? AND product_id = ?;");) {
			stm.setInt(1, super.getId());
			stm.setInt(2, product.getId());
			stm.executeUpdate();

			wishlist.remove(product);
			return true;
		} catch (SQLException e) {
			Main.printError("Remove wishlist error! " + e.getMessage());
			return false;
		}
	}

	public void deleteAccount() {
		ArrayList<Product> toRemove = new ArrayList<Product>(wishlist);
		for (Product product : toRemove) {
			removeProductFromWishlist(product);
		}

		cart.clearCart();

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE custom_wallet SET user_id = NULL WHERE user_id = ?;");) {
			stm.setInt(1, super.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update custom wallet error! " + e.getMessage());
		}

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE orders SET customer_id = NULL WHERE customer_id = ?;");) {
			stm.setInt(1, super.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update order error! " + e.getMessage());
		}

		super.deleteAccount();
	}
}