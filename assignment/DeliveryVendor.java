package assignment;

import java.util.ArrayList;

public class DeliveryVendor extends User {
    private String name;

    public DeliveryVendor() {
        this(0, "", "", '\u0000', "");
    }

    public DeliveryVendor(int id, String username, String passwordHash, char gender, String name) {
        super(id, username, passwordHash, gender);
        this.name = name;
    }

    // getters
    public String getName() {
        return name;
    }

    // method
    public void deleteAccount() {
    }

    public ArrayList<OrderItem> getOrderItems() {
        ArrayList<OrderItem> vendorOrderItems = new ArrayList<OrderItem>();

        for (OrderItem orderItem : OrderItem.getOrderItems()) {
            DeliveryVendor deliveryVendor = orderItem.getShipping().getDeliveryVendor();
            if (deliveryVendor != null && deliveryVendor.equals(this)) {
                vendorOrderItems.add(orderItem);
            }
        }

        return vendorOrderItems;
    }

    public static String validateCompanyName(String name) {
        if (name.length() > 100) {
            return "Delivery vendor name must be at most 100 characters long!";
        }

        for (User user : User.getUsers()) {
            if (user instanceof DeliveryVendor) {
                if (((DeliveryVendor) user).getName().equals(name)) {
                    return "Delivery vendor name already exists!";
                }
            }
        }

        return null;
    }
}
