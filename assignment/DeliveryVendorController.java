package assignment;

public class DeliveryVendorController extends UserController {
    private DeliveryVendor deliveryVendor;

    public DeliveryVendorController(DeliveryVendor deliveryVendor) {
        super(deliveryVendor);
        this.deliveryVendor = deliveryVendor;
    }

    public void showMenu() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Welcome, " + deliveryVendor.getUsername());
            System.out.println("[1] Manage orders");
            System.out.println("[2] Account settings");
            System.out.println("[L] Logout");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                OrderItemController.browseOrderItems(deliveryVendor.getOrderItems(), "vendor");
            } else if (choice.equals("2")) {
                if (viewAccountSettings()) {
                    break;
                }
            } else if (choice.equalsIgnoreCase("l")) {
                if (Main.showConfirmMessage("Are you sure you want to logout?")) {
                    break;
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }
}
