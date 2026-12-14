/**
 * Subclass of MenuItem representing a bakery item with warming status.
 */
public class Bakery extends MenuItem {
    private boolean isWarmed;

    public Bakery() {
        super();
        this.isWarmed = false;
    }

    public Bakery(String itemId, String itemName, double price, String category, boolean isWarmed) {
        super(itemId, itemName, price, category);
        setWarmed(isWarmed);
    }

    public boolean isWarmed() {
        return isWarmed;
    }

    public void setWarmed(boolean isWarmed) {
        this.isWarmed = isWarmed;
    }

    @Override
    public void displayInfo() {
        String warmStatus = isWarmed ? "อุ่นร้อน" : "ไม่อุ่นร้อน";
        System.out.printf("[%s] %s (%s) | สถานะ: %s | สุทธิ: %.2f บาท%n",
            itemId, itemName, category, warmStatus, calculatePrice());
    }

    @Override
    public String toCsvRow() {
        return String.format(java.util.Locale.US, "BAKERY,%s,%s,%.2f,%s,%b",
            itemId, itemName, price, category, isWarmed);
    }
}
