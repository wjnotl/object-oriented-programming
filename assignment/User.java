package assignment;

import java.util.ArrayList;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class User {
	private int id;
	private String username;
	private String passwordHash;
	private char gender;
	private LocalDateTime banExpiry;
	private String banReason;
	private static ArrayList<User> users = new ArrayList<User>();

	public static final int MIN_USERNAME_LENGTH = 2;
	public static final int MAX_USERNAME_LENGTH = 30;

	public User() {
		this(0, "", "", '\u0000');
	}

	public User(int id, String username, String passwordHash, char gender) {
		this(id, username, passwordHash, gender, null, null);
	}

	public User(int id, String username, String passwordHash, char gender, LocalDateTime banExpiry, String banReason) {
		this.id = id;
		this.username = username;
		this.passwordHash = passwordHash;
		this.gender = gender;
		this.banExpiry = banExpiry;
		this.banReason = banReason;
		users.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public LocalDateTime getBanExpiry() {
		return banExpiry;
	}

	public String getBanReason() {
		return banReason;
	}

	public static ArrayList<User> getUsers() {
		return users;
	}

	// setters
	public void setUsername(String username) {
		this.username = username;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	// methods
	public boolean getIsBanned() {
		return banExpiry != null && banExpiry.isAfter(LocalDateTime.now());
	}

	public void setBan(LocalDateTime banExpiry, String banReason) {
		this.banExpiry = banExpiry;
		this.banReason = banReason;

		if (this instanceof Customer) {
			for (Order order : ((Customer) this).getOrders()) {
				if (order.getPayment() == null) {
					order.cancelOrder();
				}
			}
		} else if (this instanceof Seller) {
			for (Store store : ((Seller) this).getStores()) {
				for (Product product : store.getProducts()) {
					product.deactivateFromWishlist();
					product.deactivateFromOrders();
					for (Variant variant : product.getVariants()) {
						variant.deactivateFromCart();
						variant.deactivateFromOrders();
					}
				}
			}
		}
	}

	public boolean checkPassword(String password) {
		return this.passwordHash.equals(toSha256(password));
	}

	public void deleteAccount() {
		users.remove(this);

		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement("DELETE FROM user WHERE id = ?;");) {
			stm.setInt(1, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Delete user error! " + e.getMessage());
		}
	}

	public static String toSha256(String password) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(password.getBytes());

			StringBuilder sb = new StringBuilder();
			for (byte b : bytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			return null;
		}
	}

	public static boolean isUserExist(String username) {
		for (User user : users) {
			if (user.username.equals(username)) {
				return true;
			}
		}
		return false;
	}

	public static String verifyUserName(String username) {
		for (User user : users) {
			if (user.username.equals(username)) {
				if (user.getIsBanned()) {
					String banTime = user.getBanExpiry().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
					return "Account Banned!\nThis account has been banned until " + banTime + "\nReason: " + user.getBanReason() + "\n";
				}
				return null;
			}
		}
		return "Username not found!";
	}

	public static User verifyUser(String username, String password) {
		for (User user : users) {
			if (user.username.equals(username)) {
				if (user.checkPassword(password)) {
					return user;
				}
				return null;
			}
		}
		return null;
	}

	public static User findByUsername(String username) {
		for (User user : users) {
			if (user.username.equals(username)) {
				return user;
			}
		}
		return null;
	}

	public static String validateUserName(String username) {
		if (!username.matches("^[a-zA-Z0-9@_.]+$")) {
			return "Invalid username format! Only letters, numbers, @_. are allowed!";
		} else if (username.length() < MIN_USERNAME_LENGTH) {
			return "Username must be at least " + MIN_USERNAME_LENGTH + " characters long!";
		} else if (username.length() > MAX_USERNAME_LENGTH) {
			return "Username must be at most " + MAX_USERNAME_LENGTH + " characters long!";
		} else if (isUserExist(username)) {
			return "Username already exists!";
		} else {
			return null;
		}
	}

	public static String validateGender(char gender) {
		if (gender != 'M' && gender != 'F') {
			return "Invalid gender!";
		} else {
			return null;
		}
	}

	public static String validatePassword(String password) {
		if (!password.matches("^[a-zA-Z0-9@#$!%*?&]+$")) {
			return "Invalid password format! Only letters, numbers, @#$!%*?& are allowed!";
		} else if (password.length() < 6) {
			return "Password must be at least 6 characters long!";
		} else if (password.length() > 20) {
			return "Password must be at most 20 characters long!";
		} else {
			return null;
		}
	}

	public static String validateConfirmPassword(String confirmPassword, String password) {
		if (!confirmPassword.equals(password)) {
			return "Passwords do not match!";
		} else {
			return null;
		}
	}

	public static String validateBanExpiry(LocalDateTime banExpiry) {
		if (banExpiry.isBefore(LocalDateTime.now())) {
			return "Ban expiry cannot be in the past!";
		}

		return null;
	}

	public static String validateBanReason(String banReason) {
		if (banReason.length() > 200) {
			return "Ban reason must be at most 200 characters long!";
		}

		return null;
	}

	public static ArrayList<User> searchByUsername(String username) {
		ArrayList<User> results = new ArrayList<>();
		for (User user : getUsers()) {
			if (user.username.contains(username) && (user instanceof Customer || user instanceof Seller)) {
				results.add(user);
			}
		}
		return results;
	}

	public static User getUserFromId(int id) {
		for (User user : users) {
			if (user.id == id) {
				return user;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE user SET username = ?, password_hash = ?, ban_expiry = ?, ban_reason = ? WHERE id = ?");) {
			stm.setString(1, username);
			stm.setString(2, passwordHash);
			stm.setTimestamp(3, banExpiry == null ? null : Timestamp.valueOf(banExpiry));
			stm.setString(4, banReason);
			stm.setInt(5, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update user error! " + e.getMessage());
		}
	}

	public String toString() {
		String userType;
		if (this instanceof Customer) {
			userType = "Customer";
		} else if (this instanceof Seller) {
			userType = "Seller";
		} else if (this instanceof Admin) {
			userType = "Admin";
		} else {
			userType = "Unknown";
		}

		return String.format("%-30s | %-8s | %-6s | %-8s |", username, userType, gender == 'M' ? "Male" : "Female",
				getIsBanned() ? "Banned" : "Active");
	}
}