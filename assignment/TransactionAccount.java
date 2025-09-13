package assignment;

public abstract class TransactionAccount {
	private double balance;

	public TransactionAccount() {
		this(0);
	}

	public TransactionAccount(double balance) {
		this.balance = balance;
	}

	// getters
	public double getBalance() {
		return balance;
	}

	// setters
	public void setBalance(double balance) {
		this.balance = balance;
	}

	// methods
	public abstract String verify();

	public abstract String charge(double amount);

	public abstract String deposit(double amount);
}