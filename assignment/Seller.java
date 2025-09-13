package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class Seller extends User {
	private ArrayList<Store> stores;
	private CustomWallet customWallet;

	public Seller() {
		this(0, "", "", '\u0000');
	}

	public Seller(int id, String username, String passwordHash, char gender) {
		this(id, username, passwordHash, gender, null, null);
	}

	public Seller(int id, String username, String passwordHash, char gender, LocalDateTime banExpiry, String banReason) {
		super(id, username, passwordHash, gender, banExpiry, banReason);
		this.stores = new ArrayList<Store>();
	}

	// getters
	public ArrayList<Store> getStores() {
		return stores;
	}

	public CustomWallet getCustomWallet() {
		return customWallet;
	}

	// setters
	public void setCustomWallet(CustomWallet customWallet) {
		this.customWallet = customWallet;
	}

	// methods
	public void deleteAccount() {
		ArrayList<Store> toRemove = new ArrayList<Store>(stores);
		for (Store store : toRemove) {
			removeStore(store);
		}

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn
						.prepareStatement("UPDATE custom_wallet SET user_id = NULL WHERE user_id = ?;");) {
			stm.setInt(1, super.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update custom wallet error! " + e.getMessage());
		}

		super.deleteAccount();
	}

	public Store addStore(int id, String storeName, String storeDescription) {
		Store store = new Store(id, storeName, storeDescription);
		stores.add(store);
		return store;
	}

	public Store addStore(String storeName, String storeDescription) {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"INSERT INTO store (name, description, seller_id) VALUES (?, ?, ?);",
						Statement.RETURN_GENERATED_KEYS);) {
			stm.setString(1, storeName);
			stm.setString(2, storeDescription);
			stm.setInt(3, super.getId());
			stm.executeUpdate();

			try (ResultSet keys = stm.getGeneratedKeys()) {
				if (keys.next()) {
					Store store = new Store(keys.getInt(1), storeName, storeDescription);
					stores.add(store);
					return store;
				} else {
					throw new SQLException("Insert failed, no ID returned.");
				}
			}

		} catch (SQLException e) {
			Main.printError("Add store error! " + e.getMessage());
			return null;
		}
	}

	public void removeStore(Store store) {
		ArrayList<Product> toRemove = new ArrayList<Product>(store.getProducts());
		for (Product product : toRemove) {
			store.removeProduct(product);
		}

		for (OrderItem orderItem : OrderItem.getOrderItems()) {
			if (orderItem.getStoreId() == store.getId()) {
				orderItem.setStoreId(0);
				orderItem.updateDb();
			}
		}

		Store.getStores().remove(store);
		stores.remove(store);

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement("DELETE FROM store WHERE id = ?;");) {
			stm.setInt(1, store.getId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Remove store error! " + e.getMessage());
		}
	}

	public String transferStoreOwnership(Store store, String username) {
		if (store.getSeller().getUsername().equals(username)) {
			return "New owner cannot be the same as the original owner!";
		}

		for (User user : User.getUsers()) {
			if (user instanceof Seller) {
				if (user.getUsername().equals(username)) {
					Seller seller = store.getSeller();

					seller.stores.remove(store);
					((Seller) user).stores.add(store);
					store.updateDb();

					return null;
				}
			}
		}

		return "Cannot find seller with username \"" + username + "\"!";
	}
}