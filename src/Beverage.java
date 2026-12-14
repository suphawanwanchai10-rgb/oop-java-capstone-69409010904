/**
 * Subclass of MenuItem representing a beverage with sweetness level and iced surcharge (+5 THB).
 */
public class Beverage extends MenuItem {
    private static final double ICED_SURCHARGE = 5.0;

    private int sweetnessLevel;
    private boolean isIced;

    public Beverage() {
        super();
        this.sweetnessLevel = 100;
        this.isIced = false;
    }

    public Beverage(String itemId, String itemName, double price, String category,
                    int sweetnessLevel, boolean isIced) {
        super(itemId, itemName, price, category);
        setSweetnessLevel(sweetnessLevel);
        setIced(isIced);
    }

    public int getSweetnessLevel() {
        return sweetnessLevel;
    }

    public void setSweetnessLevel(int sweetnessLevel) {
        if (sweetnessLevel < 0 || sweetnessLevel > 100) {
            System.out.printf(
                "[Warning] ระดับความหวานของ \"%s\" ไม่ถูกต้อง (%d%%) — ตั้งค่าเริ่มต้นเป็น 100%%%n",
                itemName, sweetnessLevel
            );
            this.sweetnessLevel = 100;
            return;
        }
        this.sweetnessLevel = sweetnessLevel;
    }

    public boolean isIced() {
        return isIced;
    }

    public void setIced(boolean isIced) {
        this.isIced = isIced;
    }

    @Override
    public double calculatePrice() {
        return super.calculatePrice() + (isIced ? ICED_SURCHARGE : 0.0);
    }

    @Override
    public void displayInfo() {
        String serveType = isIced ? "เย็น +5.00 บาท" : "ร้อน";
        System.out.printf("[%s] %s (%s - %s) | ความหวาน: %d%% | สุทธิ: %.2f บาท%n",
            itemId, itemName, category, serveType, sweetnessLevel, calculatePrice());
    }

    @Override
    public String toCsvRow() {
        return String.format(java.util.Locale.US, "BEVERAGE,%s,%s,%.2f,%s,%d,%b",
            itemId, itemName, price, category, sweetnessLevel, isIced);
    }
}
