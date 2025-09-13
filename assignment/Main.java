package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;
import java.time.LocalDateTime;

public class Main {
	private static Scanner scanner = new Scanner(System.in);
	private static final int MIN_WIDTH_TITLE_BOX = 40;

	private static final String DATABASE_NAME = "shopea";
	private static final String HOST = "localhost";
	private static final String PORT = "3306"; // default port in XAMPP
	private static final String USER = "root";
	private static final String PASSWORD = ""; // default empty password in XAMPP

	public static void main(String[] args) {
		try (Connection conn = getConnection();) {
			// banks
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM bank");) {
				while (rs.next()) {
					new Bank(rs.getInt("id"), rs.getString("name"), rs.getString("account_number"),
							rs.getString("pin_code"), rs.getBoolean("is_closed"),
							rs.getBoolean("is_blocked"), rs.getDouble("balance"));
				}
			}

			// cards
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM card");) {
				while (rs.next()) {
					new Card(rs.getString("card_number"), rs.getString("cvv"),
							rs.getString("expiry_date"), rs.getBoolean("is_blocked"), rs.getDouble("balance"));
				}
			}

			// custom wallets
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM custom_wallet");) {
				while (rs.next()) {
					new CustomWallet(rs.getInt("id"), rs.getDouble("balance"));
				}
			}

			// users
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery(
							"SELECT u.*, cw.id AS custom_wallet_id FROM user u LEFT JOIN custom_wallet cw ON u.id = cw.user_id");) {
				while (rs.next()) {
					int id = rs.getInt("id");
					String username = rs.getString("username");
					String passwordHash = rs.getString("password_hash");
					char gender = rs.getString("gender").charAt(0);
					LocalDateTime banExpiry = rs.getTimestamp("ban_expiry") == null ? null
							: rs.getTimestamp("ban_expiry").toLocalDateTime();
					String banReason = rs.getString("ban_reason");
					String user_type = rs.getString("user_type");

					if (user_type.equals("cus")) {
						Customer customer = new Customer(id, username, passwordHash, gender, banExpiry, banReason);
						customer.setCustomWallet(CustomWallet.getCustomWalletFromId(rs.getInt("custom_wallet_id")));
					} else if (user_type.equals("sel")) {
						Seller seller = new Seller(id, username, passwordHash, gender, banExpiry, banReason);
						seller.setCustomWallet(CustomWallet.getCustomWalletFromId(rs.getInt("custom_wallet_id")));
					} else if (user_type.equals("adm")) {
						new Admin(id, username, passwordHash, gender);
					} else if (user_type.equals("del")) {
						new DeliveryVendor(id, username, passwordHash, gender, rs.getString("company_name"));
					}
				}
			}

			// stores
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM store");) {
				while (rs.next()) {
					User user = User.getUserFromId(rs.getInt("seller_id"));
					if (user != null && user instanceof Seller) {
						((Seller) user).addStore(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
					}
				}
			}

			// categories
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM category");) {
				while (rs.next()) {
					new Category(rs.getInt("id"), rs.getString("name"));
				}
			}

			// products
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM product");) {
				while (rs.next()) {
					Store store = Store.getStoreFromId(rs.getInt("store_id"));
					if (store != null) {
						store.addProduct(new Product(rs.getInt("id"), rs.getString("name"), rs.getString("description"),
								Category.getCategoryFromId(rs.getInt("category_id")),
								rs.getTimestamp("created_at").toLocalDateTime()));
					}
				}
			}

			// variants
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM variant");) {
				while (rs.next()) {
					Product product = Product.getProductFromId(rs.getInt("product_id"));
					if (product != null) {
						product.addVariant(new Variant(rs.getInt("id"), rs.getString("name"), rs.getDouble("price"),
								rs.getInt("stock")));
					}
				}
			}

			// cart
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM cart");) {
				while (rs.next()) {
					User user = User.getUserFromId(rs.getInt("customer_id"));
					Variant variant = Variant.getVariantFromId(rs.getInt("variant_id"));
					if (user != null && user instanceof Customer && variant != null) {
						((Customer) user).getCart().getItems().put(variant, rs.getInt("quantity"));
					}
				}
			}

			// wishlist
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM wishlist");) {
				while (rs.next()) {
					User user = User.getUserFromId(rs.getInt("customer_id"));
					Product product = Product.getProductFromId(rs.getInt("product_id"));
					if (user != null && user instanceof Customer && product != null) {
						((Customer) user).getWishlist().add(product);
					}
				}
			}

			// shippings
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM shipping");) {
				while (rs.next()) {
					DeliveryVendor deliveryVendor = null;
					if (rs.getObject("delivery_vendor_id") != null) {
						deliveryVendor = (DeliveryVendor) User.getUserFromId(rs.getInt("delivery_vendor_id"));
					}

					new Shipping(rs.getInt("id"), rs.getString("recipient_name"), rs.getString("contact_number"),
							new Address(rs.getString("street"), rs.getString("city"), rs.getString("state"),
									rs.getString("postal_code"), rs.getString("country")),
							rs.getString("tracking_id"), rs.getString("status"), deliveryVendor);
				}
			}

			// payments
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM payment");) {
				while (rs.next()) {
					Bank bank = null;
					Card card = null;
					CustomWallet customWallet = null;

					if (rs.getObject("bank_id") != null) {
						bank = Bank.getBankFromId(rs.getInt("bank_id"));
					} else if (rs.getString("card_number") != null) {
						card = Card.getCardFromNumber(rs.getString("card_number"));
					} else if (rs.getObject("custom_wallet_id") != null) {
						customWallet = CustomWallet.getCustomWalletFromId(rs.getInt("custom_wallet_id"));
					}

					int id = rs.getInt("id");
					double amount = rs.getDouble("amount");
					String status = rs.getString("status");
					LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
					LocalDateTime processedAt = null;
					if (rs.getTimestamp("processed_at") != null) {
						processedAt = rs.getTimestamp("processed_at").toLocalDateTime();
					}

					if (bank != null) {
						new Payment(id, amount, bank, createdAt, processedAt, status);
					} else if (card != null) {
						new Payment(id, amount, card, createdAt, processedAt, status);
					} else if (customWallet != null) {
						new Payment(id, amount, customWallet, createdAt, processedAt, status);
					}
				}
			}

			// orders
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM orders");) {
				while (rs.next()) {
					int id = rs.getInt("id");
					double shippingFee = rs.getDouble("shipping_fee");
					LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();

					Order order = new Order(id, shippingFee, createdAt);

					if (rs.getObject("customer_id") != null) {
						User user = User.getUserFromId(rs.getInt("customer_id"));
						if (user != null && user instanceof Customer) {
							((Customer) user).getOrders().add(order);
						}
					}

					if (rs.getObject("payment_id") != null) {
						Payment payment = Payment.getPaymentFromId(rs.getInt("payment_id"));
						if (payment != null) {
							order.setPayment(payment);
						}
					}
				}
			}

			// order items
			try (Statement stm = conn.createStatement();
					ResultSet rs = stm.executeQuery("SELECT * FROM order_item");) {
				while (rs.next()) {
					int variantId = rs.getInt("variant_id");
					int productId = rs.getInt("product_id");
					int storeId = rs.getInt("store_id");
					String variantName = rs.getString("variant_name");
					String productName = rs.getString("product_name");
					double price = rs.getDouble("price");
					int quantity = rs.getInt("quantity");
					boolean isPayoutDone = rs.getBoolean("is_payout_done");
					boolean isRefunded = rs.getBoolean("is_refunded");

					Order order = Order.getOrderFromId(rs.getInt("order_id"));
					Shipping shipping = Shipping.getShippingFromId(rs.getInt("shipping_id"));
					if (order != null && shipping != null) {
						order.addOrderItem(new OrderItem(price, variantId, productId, storeId, variantName, productName,
								quantity, shipping, isPayoutDone, isRefunded));
					}
				}
			}
		} catch (SQLException e) {
			Main.printError(e.getMessage());
			return;
		}

		while (true) {
			Main.clearScreen();
			Main.printTitleBox("Welcome to Shopea Online Shopping");
			System.out.println("[1] Login");
			System.out.println("[2] Register");
			System.out.println("[E] Exit");
			System.out.print("\nEnter your choice: ");
			String choice = scanner.nextLine();

			if (choice.equals("1")) {
				performLogin();
			} else if (choice.equals("2")) {
				showRegisterMenu();
			} else if (choice.equalsIgnoreCase("e")) {
				if (Main.showConfirmMessage("Are you sure you want to exit?")) {
					break;
				}
			} else {
				Main.printError("Invalid choice!");
			}
		}

		Main.clearScreen();
		Main.printTitleBox("Thank you for using Shopea Online Shopping");
	}

	public static Connection getConnection() {
		try {
			return DriverManager.getConnection("jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE_NAME, USER,
					PASSWORD);
		} catch (SQLException e) {
			Main.printError("Failed to connect to database!");
		}

		return null;
	}

	public static void printTitleBox(String title) {
		int contentWidth = title.length() + 8; // 2 spaces + "::" on both sides
		int boxWidth = Math.max(MIN_WIDTH_TITLE_BOX, contentWidth);

		// keep box symmetric
		if ((boxWidth - 8 - title.length()) % 2 != 0) {
			boxWidth++;
		}

		int totalPadding = boxWidth - title.length() - 8;
		int leftPadding = totalPadding / 2;
		int rightPadding = totalPadding - leftPadding;

		String border = ":".repeat(boxWidth);
		String side = "::";
		String middle = " ".repeat(leftPadding) + title + " ".repeat(rightPadding);

		System.out.println(border);
		System.out.println(side + "  " + middle + "  " + side);
		System.out.println(border + "\n");
	}

	public static void printError(String message) {
		Main.clearScreen();
		System.out.println("Error: " + message);
		System.out.println("Press Enter to continue...");
		scanner.nextLine();
	}

	public static void clearScreen() {
		System.out.print("\033\143");
	}

	public static boolean showConfirmMessage(String message) {
		while (true) {
			Main.clearScreen();
			System.out.print(message + " (Y/N): ");
			String choice = scanner.nextLine();
			if (choice.equalsIgnoreCase("Y")) {
				return true;
			} else if (choice.equalsIgnoreCase("N")) {
				return false;
			} else {
				Main.printError("Invalid choice!");
			}
		}
	}

	private static void performLogin() {
		String username = null;
		String password = null;
		User user = null;

		while (true) {
			if (username == null) {
				password = null;

				Main.clearScreen();
				Main.printTitleBox("Login");
				System.out.println("(Leave username blank to go back)");
				System.out.print("Enter username: ");
				username = scanner.nextLine();

				if (username.isEmpty()) {
					break;
				}

				String error = User.verifyUserName(username);
				if (error != null) {
					Main.printError(error);
					username = null;
					continue;
				}
			}

			if (password == null) {
				Main.clearScreen();
				Main.printTitleBox("Login");
				System.out.println("(Leave password blank to go back)");
				System.out.println("Enter username: " + username);
				System.out.print("Enter password: ");
				password = scanner.nextLine();

				if (password.isEmpty()) {
					username = null;
					continue;
				}

				user = User.verifyUser(username, password);
				if (user == null) {
					Main.printError("Wrong password!");
					password = null;
					continue;
				}
			}

			if (user instanceof Admin) {
				new AdminController((Admin) user).showMenu();
			} else if (user instanceof Customer) {
				new CustomerController((Customer) user).showMenu();
			} else if (user instanceof Seller) {
				new SellerController((Seller) user).showMenu();
			} else if (user instanceof DeliveryVendor) {
				new DeliveryVendorController((DeliveryVendor) user).showMenu();
			} else {
				Main.printError("Unknown user type!");
			}
			break;
		}
	}

	private static void showRegisterMenu() {
		while (true) {
			Main.clearScreen();
			Main.printTitleBox("Register");
			System.out.println("[1] Customer");
			System.out.println("[2] Seller");
			System.out.println("[B] Back");
			System.out.print("\nEnter your choice: ");
			String choice = scanner.nextLine();

			if (choice.equals("1")) {
				preformRegistration("Customer");
				break;
			} else if (choice.equals("2")) {
				preformRegistration("Seller");
				break;
			} else if (choice.equalsIgnoreCase("b")) {
				break;
			} else {
				Main.printError("Invalid choice!");
			}
		}
	}

	private static void preformRegistration(String role) {
		String username = null;
		String genderInput = null;
		char gender = '\u0000';
		String password = null;
		String confirmPassword = null;

		while (true) {
			if (username == null) {
				gender = '\u0000';

				Main.clearScreen();
				Main.printTitleBox("Register as " + role);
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
				Main.printTitleBox("Register as " + role);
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
				Main.printTitleBox("Register as " + role);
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
				Main.printTitleBox("Register as " + role);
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

			String user_type = role == "Customer" ? "cus" : "sel";
			String passwordHash = User.toSha256(password);
			try (Connection conn = getConnection();) {
				int userId = 0;
				int customWalletId = 0;

				try (PreparedStatement stm = conn.prepareStatement(
						"INSERT INTO user (username, password_hash, gender, user_type) VALUES (?, ?, ?, ?);",
						Statement.RETURN_GENERATED_KEYS);) {
					stm.setString(1, username);
					stm.setString(2, passwordHash);
					stm.setString(3, Character.toString(gender));
					stm.setString(4, user_type);
					stm.executeUpdate();

					try (ResultSet keys = stm.getGeneratedKeys()) {
						if (keys.next()) {
							userId = keys.getInt(1);
						} else {
							throw new SQLException("Insert failed, no User ID returned.");
						}
					}
				}

				try (PreparedStatement stm = conn
						.prepareStatement("INSERT INTO custom_wallet (user_id, balance) VALUES (?, 0);",
								Statement.RETURN_GENERATED_KEYS);) {
					stm.setInt(1, userId);
					stm.executeUpdate();

					try (ResultSet keys = stm.getGeneratedKeys()) {
						if (keys.next()) {
							customWalletId = keys.getInt(1);
						} else {
							throw new SQLException("Insert failed, no Custom Wallet ID returned.");
						}
					}
				}

				if (role == "Customer") {
					Customer customer = new Customer(userId, username, passwordHash, gender);
					customer.setCustomWallet(new CustomWallet(customWalletId, 0));
					new CustomerController(customer).showMenu();
					return;
				} else if (role == "Seller") {
					Seller seller = new Seller(userId, username, passwordHash, gender);
					seller.setCustomWallet(new CustomWallet(customWalletId, 0));
					new SellerController(seller).showMenu();
					return;
				}
			} catch (SQLException e) {
				Main.printError("Add user error! " + e.getMessage());
				return;
			}
		}
	}
}