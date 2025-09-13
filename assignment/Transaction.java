package assignment;

import java.time.LocalDateTime;

public abstract class Transaction {
	private double amount;
	private String status;
	private TransactionAccount sourceAccount;
	private TransactionAccount destinationAccount;
	private LocalDateTime createdAt;
	private LocalDateTime processedAt;

	public Transaction(double amount, TransactionAccount sourceAccont, TransactionAccount destinationAccount) {
		this(amount, sourceAccont, destinationAccount, LocalDateTime.now(), null, "Preparing");
	}

	public Transaction(double amount, TransactionAccount sourceAccont, TransactionAccount destinationAccount, LocalDateTime createdAt, LocalDateTime processedAt, String status) {
		this.amount = amount;
		this.sourceAccount = sourceAccont;
		this.destinationAccount = destinationAccount;
		this.status = status;
		this.createdAt = createdAt;
		this.processedAt = processedAt;
	}

	// getters
	public double getAmount() {
		return amount;
	}

	public String getStatus() {
		return status;
	}

	public TransactionAccount getSourceAccount() {
		return sourceAccount;
	}

	public TransactionAccount getDestinationAccount() {
		return destinationAccount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getProcessedAt() {
		return processedAt;
	}

	// methods
	public void setProcessing() {
		this.status = "Processing";
	}

	public void setCompleted() {
		if (this.status.equals("Processing")) {
			this.status = "Completed";
			this.processedAt = LocalDateTime.now();
		}
	}

	public void setFailed() {
		if (this.status.equals("Processing")) {
			this.status = "Failed";
			this.processedAt = LocalDateTime.now();
		}
	}

	public abstract String process();
}