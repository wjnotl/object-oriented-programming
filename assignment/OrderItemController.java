package assignment;

import java.util.ArrayList;
import java.util.Scanner;

public class OrderItemController {
    private static Scanner scanner = new Scanner(System.in);
    private OrderItem orderItem;

    public OrderItemController(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public static void viewOrderItems(ArrayList<OrderItem> orderItems, boolean withOrderId, boolean withPickupStatus) {
        int dividerLength = 109;
        if (withPickupStatus) {
            dividerLength += 3 + 13;
        }
        if (withOrderId) {
            dividerLength += 3 + 12;
        }

        System.out.println("=".repeat(dividerLength));

        if (withOrderId) {
            if (withPickupStatus) {
                System.out.printf("| %-3s | %-12s | %-35s | %-20s | %8s | %14s | %-10s | %-13s |\n", "NO.", "ORDER ID",
                        "PRODUCT NAME", "VARIANT NAME", "QUANTITY", "SUBTOTAL", "STATUS", "PICKUP STATUS");
            } else {
                System.out.printf("| %-3s | %-12s | %-35s | %-20s | %8s | %14s | %-10s |\n", "NO.", "ORDER ID",
                        "PRODUCT NAME", "VARIANT NAME", "QUANTITY", "SUBTOTAL", "STATUS");
            }
        } else {
            if (withPickupStatus) {
                System.out.printf("| %-3s | %-35s | %-20s | %8s | %14s | %-10s | %-13s |\n", "NO.", "PRODUCT NAME",
                        "VARIANT NAME", "QUANTITY", "SUBTOTAL", "STATUS", "PICKUP STATUS");
            } else {
                System.out.printf("| %-3s | %-35s | %-20s | %8s | %14s | %-10s |\n", "NO.", "PRODUCT NAME",
                        "VARIANT NAME", "QUANTITY", "SUBTOTAL", "STATUS");
            }
        }

        if (!withOrderId) {
            System.out.println("=".repeat(dividerLength));
        }

        String orderId = null;
        int i = 1;
        for (OrderItem orderItem : orderItems) {
            String printOrderId = "";
            if ((orderId == null || !orderItem.getOrder().getStringId().equals(orderId)) && withOrderId) {
                System.out.println("=".repeat(dividerLength));
                orderId = orderItem.getOrder().getStringId();
                printOrderId = orderId;
            }

            if (withOrderId) {
                if (withPickupStatus) {
                    System.out.printf("| %-3s | %-12s | %s %-13s |\n", i++ + ".", printOrderId, orderItem,
                            orderItem.getShipping().getPickupStatus());
                } else {
                    System.out.printf("| %-3s | %-12s | %s\n", i++ + ".", printOrderId, orderItem);
                }
            } else {
                if (withPickupStatus) {
                    System.out.printf("| %-3s | %s %-13s |\n", i++ + ".", orderItem, orderItem.getShipping().getPickupStatus());
                } else {
                    System.out.printf("| %-3s | %s\n", i++ + ".", orderItem);
                }
            }
        }
        System.out.println("=".repeat(dividerLength));
    }

    public static void browseOrderItems(ArrayList<OrderItem> orderItems, String mode) {
        orderItems.sort((o1, o2) -> o2.getOrder().getCreatedAt().compareTo(o1.getOrder().getCreatedAt()));
        ArrayList<OrderItem> filteredOrderItems = new ArrayList<OrderItem>(orderItems);
        ArrayList<OrderItem> paginatedOrderItems = new ArrayList<OrderItem>();

        int page = 1;
        int totalPages = PaginationHelper.getTotalPages(10, orderItems.size());
        String status = null;
        String pickupStatus = null;

        boolean changed = false;

        while (true) {
            if (changed) {
                changed = false;

                filteredOrderItems = new ArrayList<OrderItem>(orderItems);
                OrderItem.filterByStatus(status, pickupStatus, filteredOrderItems);

                totalPages = PaginationHelper.getTotalPages(10, filteredOrderItems.size());
                page = 1;
            }

            Main.clearScreen();
            if (mode.equals("customer")) {
                Main.printTitleBox("My Orders");
            } else {
                Main.printTitleBox("Manage Orders");
            }

            if (filteredOrderItems.size() > 0) {
                paginatedOrderItems = PaginationHelper.getPaginatedItems(page, 10, filteredOrderItems);
                System.out.println("Order List (Page " + page + " of " + totalPages + ")");

                OrderItemController.viewOrderItems(paginatedOrderItems, true, !mode.equals("customer"));

                System.out.println("\n\nBrowse:");
                if (mode.equals("customer")) {
                    if (paginatedOrderItems.size() == 1) {
                        System.out.println("[1] View order item details");
                    } else {
                        System.out.println("[1 - " + paginatedOrderItems.size() + "] View order item details");
                    }
                } else {
                    if (paginatedOrderItems.size() == 1) {
                        System.out.println("[1] Manage order item");
                    } else {
                        System.out.println("[1 - " + paginatedOrderItems.size() + "] Manage order item");
                    }
                }
                System.out.println("[S] Filter by status");
                if (!mode.equals("customer")) {
                    System.out.println("[U] Filter by pickup status");
                }

                System.out.println("\nNavigation:");
                System.out.println("[P] Previous Page       [N] Next Page");
                System.out.println("[F] First Page          [L] Last Page");
            } else {
                System.out.println("No orders found!");
                System.out.println("\n\nBrowse:");
                System.out.println("[S] Filter by status");
                if (!mode.equals("customer")) {
                    System.out.println("[U] Filter by pickup status");
                }
            }
            System.out.println("\n[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("p") && filteredOrderItems.size() > 0) {
                if (page > 1) {
                    page--;
                } else {
                    Main.printError("You are already on the first page!");
                }
            } else if (choice.equalsIgnoreCase("n") && filteredOrderItems.size() > 0) {
                if (page < totalPages) {
                    page++;
                } else {
                    Main.printError("You are already on the last page!");
                }
            } else if (choice.equalsIgnoreCase("f") && filteredOrderItems.size() > 0) {
                page = 1;
            } else if (choice.equalsIgnoreCase("l") && filteredOrderItems.size() > 0) {
                page = totalPages;
            } else if (choice.matches("[1-9]\\d*") && filteredOrderItems.size() > 0) {
                try {
                    int choiceInt = Integer.parseInt(choice);
                    if (choiceInt > 0 && choiceInt <= paginatedOrderItems.size()) {
                        OrderItem selectedOrderItem = paginatedOrderItems.get(choiceInt - 1);
                        if (mode.equals("customer")) {
                            new OrderItemController(selectedOrderItem).viewOrderItemMenu(false);
                        } else if (mode.equals("seller")) {
                            new OrderItemController(selectedOrderItem).manageSellerOrderItem();
                        } else if (mode.equals("vendor")) {
                            if (new OrderItemController(selectedOrderItem).manageVendorOrderItem()) {
                                orderItems.remove(selectedOrderItem);
                                changed = true;
                            }
                        }
                    } else {
                        Main.printError("Invalid choice!");
                    }
                } catch (NumberFormatException e) {
                    Main.printError("Invalid choice!");
                }                
            } else if (choice.equalsIgnoreCase("s")) {
                status = chooseFilterStatus();
                changed = true;
            } else if (choice.equalsIgnoreCase("u") && !mode.equals("customer")) {
                pickupStatus = chooseFilterPickupStatus();
                changed = true;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private static String chooseFilterStatus() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Filter by status");
            System.out.println("[1] Preparing");
            System.out.println("[2] In Transit");
            System.out.println("[3] Delivered");
            System.out.println("[4] Cancelled");
            System.out.println("[C] Clear filter");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                return "Preparing";
            } else if (choice.equals("2")) {
                return "In Transit";
            } else if (choice.equals("3")) {
                return "Delivered";
            } else if (choice.equals("4")) {
                return "Cancelled";
            } else if (choice.equalsIgnoreCase("c")) {
                return null;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private static String chooseFilterPickupStatus() {
        while (true) {
            Main.clearScreen();
            Main.printTitleBox("Filter by pickup status");
            System.out.println("[1] None");
            System.out.println("[2] Requested");
            System.out.println("[3] Accepted");
            System.out.println("[C] Clear filter");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                return "None";
            } else if (choice.equals("2")) {
                return "Requested";
            } else if (choice.equals("3")) {
                return "Accepted";
            } else if (choice.equalsIgnoreCase("c")) {
                return null;
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    private void viewOrderItemDetails(boolean getPickupStatus) {
        Main.clearScreen();
        Main.printTitleBox(
                orderItem.getProductName() + " - " + orderItem.getVariantName());
        System.out.println("Quantity: " + orderItem.getQuantity());
        System.out.println(
                "Price: RM " + String.format("%.2f", orderItem.calculateTotal()));

        System.out.println("\n===== Shipping Information =====");
        System.out.println("Status: " + orderItem.getShipping().getStatus());
        if (getPickupStatus) {
            System.out.println("Pickup Status: " + orderItem.getShipping().getPickupStatus());
        }

        if (orderItem.getShipping().getTrackingID() != null) {
            System.out.println("Tracking ID: " + orderItem.getShipping().getTrackingID());
        }

        if (getPickupStatus) {
            if (orderItem.getShipping().getDeliveryVendor() != null) {
                System.out.println("Delivery Vendor: " + orderItem.getShipping().getDeliveryVendor().getName());
            }
        } else {
            if (orderItem.getShipping().getDeliveryVendor() != null
                    && orderItem.getShipping().getTrackingID() != null) {
                System.out.println("Delivery Vendor: " + orderItem.getShipping().getDeliveryVendor().getName());
            }
        }

        System.out.println("Recipient: " + orderItem.getShipping().getRecipientName());
        System.out.println("Contact: " + orderItem.getShipping().getContactNumber());
        System.out.println("Address: " + orderItem.getShipping().getAddress() + "\n\n");
    }

    public void viewOrderItemMenu(boolean fromOrder) {
        while (true) {
            viewOrderItemDetails(false);

            if (!fromOrder) {
                System.out.println("[O] Order details");
            }

            if (orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getTrackingID() == null) {
                System.out.println("[C] Cancel");
            }
            System.out.println("[B] Back");

            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("c") && orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getTrackingID() == null) {
                if (Main.showConfirmMessage("Are you sure you want to cancel this order item?")) {
                    if (orderItem.cancelOrderItem()) {
                        Main.clearScreen();
                        System.out.println("Order item cancelled successfully!");
                        System.out.println("Press Enter to continue...");
                        scanner.nextLine();
                    } else {
                        Main.printError("Order item cannot be cancelled!");
                    }
                }
            } else if (choice.equalsIgnoreCase("o") && !fromOrder) {
                new OrderController(orderItem.getOrder()).viewOrderDetails();
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }

    public void manageSellerOrderItem() {

        while (true) {
            viewOrderItemDetails(true);

            if (orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getDeliveryVendor() == null) {
                System.out.println("[R] Request for Pickup");
            } else if (orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getDeliveryVendor() != null
                    && orderItem.getShipping().getTrackingID() == null) {
                System.out.println("[R] Remove request for pickup");
            }
            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                break;
            } else if (choice.equalsIgnoreCase("r") && orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getDeliveryVendor() == null) {
                new ShippingController(orderItem.getShipping()).requestForPickup();
            } else if (orderItem.getShipping().getStatus().equals("Preparing")
                    && orderItem.getShipping().getDeliveryVendor() != null
                    && orderItem.getShipping().getTrackingID() == null) {
                if (Main.showConfirmMessage("Are you sure you want to remove request for pickup?")) {
                    orderItem.getShipping().setDeliveryVendor(null);
                    orderItem.getShipping().updateDb();

                    Main.clearScreen();
                    System.out.println("Request for pickup removed successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }

    }

    public boolean manageVendorOrderItem() {
        while (true) {
            viewOrderItemDetails(true);

            if (orderItem.getShipping().getTrackingID() == null) {
                System.out.println("[A] Accept Request for Pickup");
                System.out.println("[R] Reject Request for Pickup");
            } else {
                if (orderItem.getShipping().getStatus().equals("Preparing")) {
                    System.out.println("[C] Change Status to In Transit");
                } else if (orderItem.getShipping().getStatus().equals("In Transit")) {
                    System.out.println("[C] Change Status to Delivered");
                }
            }

            System.out.println("[B] Back");
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("b")) {
                return false;
            } else if (choice.equalsIgnoreCase("a") && orderItem.getShipping().getTrackingID() == null) {
                if (Main.showConfirmMessage("Are you sure you want to accept request for pickup?")) {
                    new ShippingController(orderItem.getShipping()).setTrackingID();
                }
            } else if (choice.equalsIgnoreCase("r") && orderItem.getShipping().getTrackingID() == null) {
                if (Main.showConfirmMessage("Are you sure you want to reject request for pickup?")) {
                    orderItem.getShipping().setDeliveryVendor(null);
                    orderItem.getShipping().updateDb();

                    Main.clearScreen();
                    System.out.println("Request for pickup rejected successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                    return true;
                }
            } else if (choice.equalsIgnoreCase("c") && orderItem.getShipping().getStatus().equals("Preparing")) {
                if (Main.showConfirmMessage("Are you sure you want to change status to In Transit?")) {
                    orderItem.getShipping().setStatus("In Transit");
                    orderItem.getShipping().updateDb();

                    Main.clearScreen();
                    System.out.println("Status changed successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }
            } else if (choice.equalsIgnoreCase("c") && orderItem.getShipping().getStatus().equals("In Transit")) {
                if (Main.showConfirmMessage("Are you sure you want to change status to Delivered?")) {
                    orderItem.getShipping().setStatus("Delivered");
                    orderItem.getShipping().updateDb();
                    orderItem.executePayout();

                    Main.clearScreen();
                    System.out.println("Status changed successfully!");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }
            } else {
                Main.printError("Invalid choice!");
            }
        }
    }
}
