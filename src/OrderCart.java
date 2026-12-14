import java.util.ArrayList;
import java.util.Iterator;

/**
 * Manages an order cart storing MenuItem objects polymorphically (Beverage & Bakery).
 */
public class OrderCart {
    private String orderId;
    private final ArrayList<MenuItem> items;

    public OrderCart() {
        this("ORD-000");
    }

    public OrderCart(String orderId) {
        this.orderId = orderId;
        this.items = new ArrayList<>();
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public ArrayList<MenuItem> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Adds a MenuItem to the cart.
     *
     * @param item menu item to add
     * @throws InvalidOrderException if item is null
     */
    public void addItem(MenuItem item) throws InvalidOrderException {
        if (item == null) {
            throw new InvalidOrderException("ไม่สามารถเพิ่มรายการที่เป็นค่าว่าง (null) ลงในตะกร้าได้");
        }
        items.add(item);
        System.out.printf("+ เพิ่มรายการ: [%s] %s (ราคาสุทธิ %.2f บาท)%n",
            item.getItemId(), item.getItemName(), item.calculatePrice());
    }

    /**
     * Removes the first item matching the given itemId from the cart.
     *
     * @param itemId code of item to remove
     * @throws InvalidOrderException if itemId is blank or not found in cart
     */
    public void removeItem(String itemId) throws InvalidOrderException {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new InvalidOrderException("รหัสสินค้าที่ต้องการลบต้องไม่เป็นค่าว่าง");
        }

        Iterator<MenuItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            MenuItem current = iterator.next();
            if (itemId.equalsIgnoreCase(current.getItemId())) {
                iterator.remove();
                System.out.printf("- ลบรายการ: [%s] %s ออกจากตะกร้าแล้ว%n",
                    current.getItemId(), current.getItemName());
                return;
            }
        }
        throw new InvalidOrderException("ไม่พบรหัสสินค้า \"" + itemId + "\" ในตะกร้า");
    }

    /**
     * Clears all items from the cart after checkout.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Calculates the grand total across all items using polymorphic calculatePrice().
     *
     * @return total price in THB
     */
    public double getGrandTotal() {
        double total = 0.0;
        for (MenuItem item : items) {
            total += item.calculatePrice();
        }
        return total;
    }

    /**
     * Prints a formatted receipt listing all items and grand total.
     */
    public void printReceipt() {
        System.out.println("====================================================");
        System.out.printf("                 RECEIPT (%s)%n", orderId);
        System.out.println("====================================================");
        if (items.isEmpty()) {
            System.out.println("  (ไม่มีรายการสินค้าในตะกร้า)");
        } else {
            int index = 1;
            for (MenuItem item : items) {
                System.out.printf("%d. ", index++);
                item.displayInfo();
            }
        }
        System.out.println("----------------------------------------------------");
        System.out.printf("จำนวนรายการทั้งหมด: %d รายการ%n", items.size());
        System.out.printf("ยอดรวมสุทธิ (Subtotal): %.2f บาท%n", getGrandTotal());
        System.out.println("====================================================");
    }
}
