package assignment;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class OrderItem {
	private int variantId;
	private int productId;
	private int storeId;
	private double price;
	private String productName;
	private String variantName;
	private int quantity;
	private Shipping shipping;
	private boolean isPayoutDone;
	private boolean isRefunded;

	private static ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();

	public OrderItem() {
		this(0, 0, 0, 0, "", "", 0, new Shipping());
	}

	public OrderItem(double price, int variantId, int productId, int storeId, String variantName, String productName, int quantity,
			Shipping shipping) {
		this(price, variantId, productId, storeId, variantName, productName, quantity, shipping, false, false);
	}

	public OrderItem(double price, int variantId, int productId, int storeId, String variantName, String productName, int quantity,
			Shipping shipping, boolean isPayoutDone, boolean isRefunded) {
		this.price = price;
		this.variantId = variantId;
		this.productId = productId;
		this.storeId = storeId;
		this.variantName = variantName;
		this.productName = productName;
		this.quantity = quantity;
		this.shipping = shipping;
		this.isPayoutDone = isPayoutDone;
		this.isRefunded = isRefunded;
		orderItems.add(this);
	}

	// getters
	public int getVariantId() {
		return variantId;
	}

	public int getProductId() {
		return productId;
	}

	public int getStoreId() {
		return storeId;
	}

	public String getVariantName() {
		return variantName;
	}

	public String getVariantName(int maxLength) {
		return variantName.length() > maxLength ? variantName.substring(0, maxLength - 3) + "..." : variantName;
	}

	public String getProductName() {
		return productName;
	}

	public String getProductName(int maxLength) {
		return productName.length() > maxLength ? productName.substring(0, maxLength - 3) + "..." : productName;
	}

	public int getQuantity() {
		return quantity;
	}

	public Shipping getShipping() {
		return shipping;
	}

	public boolean getIsRefunded() {
		return isRefunded;
	}

	public boolean getIsPayoutDone() {
		return isPayoutDone;
	}

	public static ArrayList<OrderItem> getOrderItems() {
		return orderItems;
	}

	// setters
	public void setProductId(int productId) {
		this.productId = productId;
	}

	public void setStoreId(int storeId) {
		this.storeId = storeId;
	}

	public void setVariantName(String variantName) {
		this.variantName = variantName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public void setIsPayoutDone(boolean isPayoutDone) {
		this.isPayoutDone = isPayoutDone;
	}

	public void setIsRefunded(boolean isRefunded) {
		this.isRefunded = isRefunded;
	}

	// methods
	public Order getOrder() {
		for (Order order : Order.getOrders()) {
			if (order.getOrderItems().contains(this)) {
				return order;
			}
		}

		return null;
	}

	public double calculateTotal() {
		return price * quantity;
	}

	public boolean cancelOrderItem() {
		if ((shipping.getStatus().equals("Preparing") || shipping.getStatus().equals("Unprepared")) && shipping.getTrackingID() == null) {
			Variant variant = Variant.getVariantFromId(this.getVariantId());
			if (variant != null) {
				variant.setStock(variant.getStock() + quantity);
				variant.updateDb();
			}

			refundMoney();

			shipping.setStatus("Cancelled");
			shipping.setDeliveryVendor(null);
			shipping.updateDb();

			return true;
		}

		return false;
	}

	public void refundMoney() {
		if (!this.isRefunded) {
			this.setIsRefunded(true);
			this.updateDb();

			if (this.getOrder().getPayment() != null && this.getOrder().getCustomer() != null) {
				boolean storeHasRefunded = true;
				for (OrderItem orderItem : this.getOrder().getOrderItems()) {
					if (orderItem.getStoreId() == this.getStoreId() && !orderItem.getIsRefunded()) {
						storeHasRefunded = false;
						break;
					}
				}

				double refundAmount = this.calculateTotal();
				if (storeHasRefunded) {
					refundAmount += 5;
				}

				new Refund(refundAmount, this.getOrder().getCustomer().getCustomWallet()).process();
			}
		}
	}

	public void executePayout() {
		if (!isPayoutDone) {
			this.setIsPayoutDone(true);
			this.updateDb();

			Store store = Store.getStoreFromId(this.getStoreId());
			if (store != null && store.getSeller() != null) {
				new PayOut(this.calculateTotal(), store.getSeller().getCustomWallet()).process();
			}
		}
	}

	public static void filterByStatus(String status, String pickupStatus, ArrayList<OrderItem> orderItems) {
		if (status != null) {
			for (int i = 0; i < orderItems.size(); i++) {
				if (!orderItems.get(i).getShipping().getStatus().equals(status)) {
					orderItems.remove(i);
					i--;
				}
			}
		}
		if (pickupStatus != null) {
			for (int i = 0; i < orderItems.size(); i++) {
				if (!orderItems.get(i).getShipping().getPickupStatus().equals(pickupStatus)) {
					orderItems.remove(i);
					i--;
				}
			}
		}
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE order_item SET product_id = ?, store_id = ?, variant_name = ?, product_name = ?, is_payout_done = ?, is_refunded = ? WHERE order_id = ? AND variant_id = ?");) {
			Product product = Product.getProductFromId(this.getProductId());
			if (product != null) {
				stm.setInt(1, getProductId());
			} else {
				stm.setNull(1, Types.INTEGER);
			}

			Store store = Store.getStoreFromId(this.getStoreId());
			if (store != null) {
				stm.setInt(2, getStoreId());
			} else {
				stm.setNull(2, Types.INTEGER);
			}

			stm.setString(3, variantName);
			stm.setString(4, productName);
			stm.setBoolean(5, isPayoutDone);
			stm.setBoolean(6, isRefunded);
			stm.setInt(7, getOrder().getId());
			stm.setInt(8, getVariantId());
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update order item error! " + e.getMessage());
		}
	}

	public String toString() {
		return String.format("%-35s | %-20s | %8s | %14s | %-10s |", getProductName(35), getVariantName(20), quantity,
				String.format("RM %.2f", calculateTotal()), shipping.getStatus());
	}
}