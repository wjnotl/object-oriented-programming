package assignment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public abstract class UserController {
	protected static Scanner scanner = new Scanner(System.in);
	private User user;

	public UserController(User user) {
		this.user = user;
	}

	public abstract void showMenu();

	public boolean viewAccountSettings() {
		while (true) {
			Main.clearScreen();
			Main.printTitleBox("Account settings");

			if (user.getUsername().equals("admin")) {
				System.out.println("[C] Change password");
			} else {
				System.out.println("[1] Change username");
				System.out.println("[2] Change password");
				if (!(user instanceof DeliveryVendor)) {
					System.out.println("[3] Delete account");
				}
			}

			System.out.println("[B] Back");
			System.out.print("\nEnter your choice: ");

			String choice = scanner.nextLine();

			if (choice.equals("1") && !user.getUsername().equals("admin")) {
				if (changeUsername()) {
					return true;
				}
			} else if (choice.equals("2") && !user.getUsername().equals("admin")) {
				if (changePassword()) {
					return true;
				}
			} else if (choice.equals("3") && !(user instanceof DeliveryVendor) && !user.getUsername().equals("admin")) {
				if (deleteAccount()) {
					return true;
				}
			} else if (choice.equals("c") && user.getUsername().equals("admin")) {
				if (changePassword()) {
					return true;
				}
			} else if (choice.equalsIgnoreCase("b")) {

				return false;
			} else {
				Main.printError("Invalid choice!");
			}
		}
	}

	private boolean changeUsername() {
		String username = null;
		String password = null;

		while (true) {
			if (username == null) {
				password = null;

				Main.clearScreen();
				Main.printTitleBox("Change Username");
				System.out.println("(Leave username blank to go back)");
				System.out.print("Enter username: ");
				username = scanner.nextLine();

				if (username.isEmpty()) {

					return false;
				}

				String error = User.validateUserName(username);
				if (error != null) {
					Main.printError(error);
					username = null;
					continue;
				}
			}

			if (password == null) {
				Main.clearScreen();
				Main.printTitleBox("Change Username");
				System.out.println("(Leave password blank to go back)");
				System.out.println("Enter username: " + username);
				System.out.print("Enter password: ");
				password = scanner.nextLine();

				if (password.isEmpty()) {
					username = null;
					continue;
				}

				if (!user.checkPassword(password)) {
					Main.printError("Wrong password!");
					password = null;
					continue;
				}
			}

			user.setUsername(username);
			user.updateDb();

			Main.clearScreen();
			System.out.println("Username changed successfully!");
			System.out.println("Press Enter to continue...");
			scanner.nextLine();

			return true;
		}
	}

	private boolean changePassword() {

		String currentPassword = null;
		String newPassword = null;
		String confirmNewPassword = null;

		while (true) {
			if (currentPassword == null) {
				newPassword = null;

				Main.clearScreen();
				Main.printTitleBox("Change Password");
				System.out.println("(Leave current password blank to go back)");
				System.out.print("Enter current password: ");
				currentPassword = scanner.nextLine();

				if (currentPassword.isEmpty()) {

					return false;
				}

				if (!user.checkPassword(currentPassword)) {
					Main.printError("Wrong password!");
					currentPassword = null;
					continue;
				}
			}

			if (newPassword == null) {
				confirmNewPassword = null;

				Main.clearScreen();
				Main.printTitleBox("Change Password");
				System.out.println("(Leave new password blank to go back)");
				System.out.println("Enter current password: " + currentPassword);
				System.out.print("Enter new password: ");
				newPassword = scanner.nextLine();

				if (newPassword.isEmpty()) {
					currentPassword = null;
					continue;
				}

				if (user.checkPassword(newPassword)) {
					Main.printError("New password cannot be the same as the current password!");
					newPassword = null;
					continue;
				}

				String error = User.validatePassword(newPassword);
				if (error != null) {
					Main.printError(error);
					newPassword = null;
					continue;
				}
			}

			if (confirmNewPassword == null) {
				Main.clearScreen();
				Main.printTitleBox("Change Password");
				System.out.println("(Leave new password blank to go back)");
				System.out.println("Enter current password: " + currentPassword);
				System.out.println("Enter new password: " + newPassword);
				System.out.print("Enter new password again: ");
				confirmNewPassword = scanner.nextLine();

				if (confirmNewPassword.isEmpty()) {
					newPassword = null;
					continue;
				}

				String error = User.validateConfirmPassword(confirmNewPassword, newPassword);
				if (error != null) {
					Main.printError(error);
					confirmNewPassword = null;
					continue;
				}
			}

			user.setPasswordHash(User.toSha256(newPassword));
			user.updateDb();

			Main.clearScreen();
			System.out.println("Password changed successfully!");
			System.out.println("Press Enter to continue...");
			scanner.nextLine();

			return true;
		}
	}

	private boolean deleteAccount() {
		if (!Main.showConfirmMessage("Are you sure you want to delete your account?")) {
			return false;
		}

		while (true) {
			Main.clearScreen();
			Main.printTitleBox("Delete Account");
			System.out.println("(Leave password blank to go back)");
			System.out.print("Enter password: ");
			String password = scanner.nextLine();

			if (password.isEmpty()) {
				return false;
			}

			if (!user.checkPassword(password)) {
				Main.printError("Wrong password!");
				continue;
			}

			user.deleteAccount();
			Main.clearScreen();
			System.out.println("Account deleted successfully!");
			System.out.println("Press Enter to continue...");
			scanner.nextLine();
			return true;
		}
	}

	public boolean banAccount() {
		LocalDateTime banExpiry = null;
		String banReason = null;

		int[] banExpiryChoices = { 1, 3, 7, 14, 30 };

		while (true) {

			if (banExpiry == null) {
				banReason = null;

				Main.clearScreen();
				Main.printTitleBox("Ban User");
				System.out.println("Choose how long you want to ban this user:");

				int i = 1;
				for (int days : banExpiryChoices) {
					System.out.println("[" + i++ + "] " + days + " days");
				}
				System.out.println("[B] Back");
				System.out.print("\nEnter your choice: ");
				String choice = scanner.nextLine();

				if (choice.equals("b")) {
					return false;
				}

				try {
					int choiceInt = Integer.parseInt(choice);
					if (choiceInt > 0 && choiceInt <= banExpiryChoices.length) {
						banExpiry = LocalDateTime.now().plusDays(banExpiryChoices[choiceInt - 1]);
					} else {
						Main.printError("Invalid choice!");
						continue;
					}
				} catch (NumberFormatException e) {
					Main.printError("Invalid choice!");
					continue;
				}

				String error = User.validateBanExpiry(banExpiry);
				if (error != null) {
					Main.printError(error);
					banExpiry = null;
					continue;
				}
			}

			if (banReason == null) {
				Main.clearScreen();
				Main.printTitleBox("Ban User");
				System.out.println("(Leave ban reason blank to go back)");
				System.out.print("Enter ban reason: ");
				banReason = scanner.nextLine();

				if (banReason.isEmpty()) {
					banReason = null;
					continue;
				}

				String error = User.validateBanReason(banReason);
				if (error != null) {
					Main.printError(error);
					banReason = null;
					continue;
				}
			}

			user.setBan(banExpiry, banReason);
			user.updateDb();

			Main.clearScreen();
			System.out.println("User banned successfully!");
			System.out.println("Press Enter to continue...");
			scanner.nextLine();

			return true;
		}
	}

	public boolean unbanAccount() {
		while (true) {
			Main.clearScreen();
			Main.printTitleBox("Unban User");
			System.out.println(
					"Ban expiry: " + user.getBanExpiry().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
			System.out.println("Ban reason: " + user.getBanReason());

			System.out.println("\n[U] Unban user");
			System.out.println("[B] Back");
			System.out.print("\nEnter your choice: ");
			String choice = scanner.nextLine();

			if (choice.equalsIgnoreCase("b")) {
				return false;
			} else if (choice.equalsIgnoreCase("u")) {
				if (Main.showConfirmMessage("Are you sure you want to unban this user?")) {
					user.setBan(null, null);
					user.updateDb();

					Main.clearScreen();
					System.out.println("User unbanned successfully!");
					System.out.println("Press Enter to continue...");
					scanner.nextLine();
					return true;
				}
			} else {
				Main.printError("Invalid choice!");
			}
		}
	}
}