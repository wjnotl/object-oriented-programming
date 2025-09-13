package assignment;

public class Admin extends User {
	public Admin() {
		this(0, "", "", '\u0000');
	}

	public Admin(int id, String username, String passwordHash, char gender) {
		super(id, username, passwordHash, gender);
	}

	// methods
	public void deleteAccount() {
		if (super.getUsername().equals("admin")) {
			Main.printError("Cannot delete admin!");
			return;
		}

		super.deleteAccount();
	}
}