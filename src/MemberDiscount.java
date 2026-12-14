/**
 * Percentage-based member discount (default 10% off).
 */
public class MemberDiscount implements Discountable {
    private final String memberTier;
    private final double discountRate;

    /**
     * Default constructor creating a Standard 10% member discount.
     */
    public MemberDiscount() {
        this("Standard", 0.10);
    }

    /**
     * Parameterized constructor with custom tier name and discount rate.
     *
     * @param memberTier   tier label (e.g., Standard, Gold)
     * @param discountRate rate between 0.0 and 1.0 (e.g., 0.10 for 10%)
     */
    public MemberDiscount(String memberTier, double discountRate) {
        this.memberTier = memberTier;
        if (discountRate < 0.0 || discountRate > 1.0) {
            System.out.println("[Warning] อัตราส่วนลดสมาชิกต้องอยู่ระหว่าง 0.0 - 1.0 จึงตั้งค่าเป็น 10%");
            this.discountRate = 0.10;
        } else {
            this.discountRate = discountRate;
        }
    }

    public String getMemberTier() {
        return memberTier;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    @Override
    public double applyDiscount(double totalAmount) {
        if (totalAmount <= 0) {
            return 0.0;
        }
        double discount = totalAmount * discountRate;
        double netTotal = totalAmount - discount;
        System.out.printf("ใช้สิทธิ์ MemberDiscount (%s %.0f%%): ลด %.2f บาท%n",
            memberTier, discountRate * 100, discount);
        return netTotal;
    }
}
