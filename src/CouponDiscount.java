/**
 * Fixed-amount coupon discount applied when meeting a minimum purchase threshold.
 */
public class CouponDiscount implements Discountable {
    private final String couponCode;
    private final double discountAmount;
    private final double minPurchase;

    /**
     * Default constructor: 20 THB off on orders of at least 100 THB.
     */
    public CouponDiscount() {
        this("COFFEE20", 20.0, 100.0);
    }

    /**
     * Parameterized constructor for custom coupon rules.
     *
     * @param couponCode     coupon code label
     * @param discountAmount fixed discount in THB
     * @param minPurchase    minimum spend required in THB
     */
    public CouponDiscount(String couponCode, double discountAmount, double minPurchase) {
        this.couponCode = couponCode;
        this.discountAmount = Math.max(0.0, discountAmount);
        this.minPurchase = Math.max(0.0, minPurchase);
    }

    public String getCouponCode() {
        return couponCode;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getMinPurchase() {
        return minPurchase;
    }

    @Override
    public double applyDiscount(double totalAmount) {
        if (totalAmount <= 0) {
            return 0.0;
        }
        if (totalAmount < minPurchase) {
            System.out.printf("คูปอง %s ใช้ไม่ได้ (ยอดซื้อ %.2f บาท ไม่ถึงขั้นต่ำ %.2f บาท)%n",
                couponCode, totalAmount, minPurchase);
            return totalAmount;
        }
        double netTotal = Math.max(0.0, totalAmount - discountAmount);
        System.out.printf("ใช้คูปอง CouponDiscount [%s]: ลด %.2f บาท (เมื่อซื้อครบ %.2f บาท)%n",
            couponCode, totalAmount - netTotal, minPurchase);
        return netTotal;
    }
}
