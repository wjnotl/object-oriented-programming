package assignment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class Order {
	private int id;
	private ArrayList<OrderItem> orderItems;
	private double totalShippingFee;
	private Payment payment;
	private LocalDateTime createdAt;

	private static ArrayList<Order> orders = new ArrayList<Order>();

	private static final int UNPAID_TIMEOUT_MIN = 30;

	public Order() {
		this(0, 0);
	}

	public Order(int id, double shippingTotal) {
		this(id, shippingTotal, LocalDateTime.now());
	}

	public Order(int id, double shippingTotal, LocalDateTime createdAt) {
		this.id = id;
		this.orderItems = new ArrayList<OrderItem>();
		this.totalShippingFee = shippingTotal;
		this.createdAt = createdAt;
		orders.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	public ArrayList<OrderItem> getOrderItems() {
		return orderItems;
	}

	public double getTotalShippingFee() {
		return totalShippingFee;
	}

	public Payment getPayment() {
		return payment;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public static ArrayList<Order> getOrders() {
		return orders;
	}

	// setters
	public void setPayment(Payment payment) {
		this.payment = payment;
	}

	// methods
	public String getStringId() {
		return "O" + String.format("%011d", id);
	}

	public void addOrderItem(OrderItem orderItem) {
		orderItems.add(orderItem);
	}

	public Customer getCustomer() {
		for (User user : User.getUsers()) {
			if (user instanceof Customer && ((Customer) user).getOrders().contains(this)) {
				return (Customer) user;
			}
		}
		return null;
	}

	public double calculateItemsTotal() {
		double total = 0;
		for (OrderItem orderItem : orderItems) {
			total += orderItem.calculateTotal();
		}
		return total;
	}

	public void cancelOrder() {
		if (payment == null) {
			for (OrderItem orderItem : orderItems) {
				if (orderItem.getShipping().getStatus() != "Cancelled") {
					orderItem.cancelOrderItem();
				}
			}
			if (getCustomer() != null && getCustomer().getOrders().contains(this)) {
				getCustomer().getOrders().remove(this);
			}
			orders.remove(this);
		}
	}

	public void cancelIfTimeout() {
		if (payment == null && createdAt.plusMinutes(UNPAID_TIMEOUT_MIN).isBefore(LocalDateTime.now())) {
			cancelOrder();
		}
	}

	public static Order getOrderFromId(int id) {
		for (Order order : orders) {
			if (order.getId() == id) {
				return order;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE orders SET payment_id = ?, customer_id = ? WHERE id = ?;");) {
			
			if (payment == null) {
				stm.setNull(1, Types.INTEGER);
			} else {
				stm.setInt(1, payment.getId());
			}

			if (getCustomer() == null) {
				stm.setNull(2, Types.INTEGER);
			} else {
				stm.setInt(2, getCustomer().getId());
			}
			stm.setInt(3, id);
			stm.executeUpdate();
			
		} catch (SQLException e) {
			Main.printError("Update order error! " + e.getMessage());
		}
	}
}