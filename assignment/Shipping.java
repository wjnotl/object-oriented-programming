package assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

public class Shipping {
	private int id;
	private String recipientName;
	private String contactNumber;
	private Address address;
	private String trackingID;
	private String status;
	private DeliveryVendor deliveryVendor;

	private static ArrayList<Shipping> shippings = new ArrayList<Shipping>();

	public Shipping() {
		this(0, "", "", new Address());
	}

	public Shipping(int id, String recipientName, String contactNumber, Address address) {
		this(id, recipientName, contactNumber, address, null, "Unprepared", null);
	}

	public Shipping(int id, String recipientName, String contactNumber, Address address, String trackingID,
			String status, DeliveryVendor deliveryVendor) {
		this.id = id;
		this.recipientName = recipientName;
		this.contactNumber = contactNumber;
		this.address = address;
		this.trackingID = trackingID;
		this.status = status;
		this.deliveryVendor = deliveryVendor;

		shippings.add(this);
	}

	// getters
	public int getId() {
		return id;
	}

	public String getRecipientName() {
		return recipientName;
	}

	public String getContactNumber() {
		return contactNumber;
	}

	public Address getAddress() {
		return address;
	}

	public String getTrackingID() {
		return trackingID;
	}

	public String getStatus() {
		return status;
	}

	public DeliveryVendor getDeliveryVendor() {
		return deliveryVendor;
	}

	// setters
	public void setStatus(String status) {
		this.status = status;
	}

	public void setTrackingID(String trackingID) {
		this.trackingID = trackingID;
	}

	public void setDeliveryVendor(DeliveryVendor deliveryVendor) {
		this.deliveryVendor = deliveryVendor;
	}

	// methods
	public String getPickupStatus() {
		if (deliveryVendor == null) {
			return "None";
		}

		if (trackingID == null) {
			return "Requested";
		}

		return "Accepted";
	}

	public static String validateRecipientName(String recipientName) {
		if (recipientName.length() > 50) {
			return "Recipient name must be at most 50 characters long!";
		}

		return null;
	}

	public static String validateContactNumber(String contactNumber) {
		if (!contactNumber.matches("^\\+\\d{1,4} \\d{6,15}$")) {
			return "Invalid contact number format!\nUse +<country code> <number>\nExample: +60 123456789";
		}

		return null;
	}

	public static String validateTrackingID(String trackingID) {
		if (trackingID == null || trackingID.trim().isEmpty()) {
			return "Tracking ID cannot be empty!";
		}
		if (trackingID.length() > 30) {
			return "Tracking ID must be at most 30 characters long!";
		}

		return null;
	}

	public static String validateConfirmTrackingID(String confirmTrackingID, String trackingID) {
		if (!confirmTrackingID.equals(trackingID)) {
			return "Tracking IDs do not match!";
		}

		return null;
	}

	public static Shipping getShippingFromId(int id) {
		for (Shipping shipping : shippings) {
			if (shipping.id == id) {
				return shipping;
			}
		}
		return null;
	}

	public void updateDb() {
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"UPDATE shipping SET status = ?, tracking_id = ?, delivery_vendor_id = ? WHERE id = ?;");) {
			stm.setString(1, status);
			stm.setString(2, trackingID);
			if (deliveryVendor != null) {
				stm.setInt(3, deliveryVendor.getId());
			} else {
				stm.setNull(3, Types.INTEGER);
			}
			stm.setInt(4, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			Main.printError("Update shipping error! " + e.getMessage());
		}
	}

	public Shipping clone() {
		String street = address.getStreet();
		String city = address.getCity();
		String state = address.getState();
		String postalCode = address.getPostalCode();
		String country = address.getCountry();
		try (Connection conn = Main.getConnection();
				PreparedStatement stm = conn.prepareStatement(
						"INSERT INTO shipping (recipient_name, contact_number, street, city, state, postal_code, country, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?);",
						Statement.RETURN_GENERATED_KEYS);) {
			stm.setString(1, recipientName);
			stm.setString(2, contactNumber);
			stm.setString(3, street);
			stm.setString(4, city);
			stm.setString(5, state);
			stm.setString(6, postalCode);
			stm.setString(7, country);
			stm.setString(8, status);
			stm.executeUpdate();

			try (ResultSet keys = stm.getGeneratedKeys()) {
				if (keys.next()) {
					return new Shipping(keys.getInt(1), recipientName, contactNumber,
							new Address(street, city, state, postalCode, country), trackingID, status, deliveryVendor);
				} else {
					throw new SQLException("Insert failed, no ID returned.");
				}
			}
		} catch (SQLException e) {
			Main.printError("Add shipping error! " + e.getMessage());
			return null;
		}
	}
}