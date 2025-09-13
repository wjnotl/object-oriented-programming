package assignment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Timestamp;

public class Payment extends Transaction {
	private int id;
	private static ArrayList<Payment> payments = new ArrayList<Payment>();

	public Payment(int id, double amount, TransactionAccount sourceAccount) {
		super(amount, sourceAccount, null);
		this.id = id;
		payments.add(this);
	}

	public Payment(int id, double amount, TransactionAccount sourceAccount, LocalDateTime createdAt,
			LocalDateTime processedAt, String status) {
		super(amount, sourceAccount, null, createdAt, processedAt, status);
		this.id = id;
		payments.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	// methods
	public String process() {
		if (super.getStatus().equals("Processing")) {
			return "Transaction already processing!";
		}

		if (super.getProcessedAt() != null) {
			return "Transaction already processed!";
		}

		super.setProcessing();
		this.updateDb();

		Object systemBank = Bank.getBank("Maybank", "0123456789012345", "123456");
		if (systemBank == null) {
			super.setFailed();
			this.updateDb();
			return "System bank not found!";
		} else if (systemBank instanceof String) {
			super.setFailed();
			this.updateDb();
			return "System Bank " + (String) systemBank;
		}

		String error = super.getSourceAccount().charge(super.getAmount());
		if (error != null) {
			super.setFailed();
			this.updateDb();
			return error;
		}

		if (!(super.getSourceAccount() instanceof CustomWallet)) {
			error = ((Bank) systemBank).deposit(super.getAmount());
			if (error != null) {
				super.getSourceAccount().deposit(super.getAmount());
				super.setFailed();
				this.updateDb();
				return "System Bank " + error;
			}
		}

		super.setCompleted();
		this.updateDb();
		return null;
	}

	public static Payment getPaymentFromId(int id) {
		for (Payment payment : payments) {
			if (payment.id == id) {
				return payment;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn
						.prepareStatement("UPDATE payment SET status = ?, processed_at = ? WHERE id = ?;");) {
			stm.setString(1, super.getStatus());

			if (super.getProcessedAt() == null) {
				stm.setNull(2, Types.TIMESTAMP);
			} else {
				stm.setTimestamp(2, Timestamp.valueOf(super.getProcessedAt()));
			}
			stm.setInt(3, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update payment error! " + e.getMessage());
		}
	}
}