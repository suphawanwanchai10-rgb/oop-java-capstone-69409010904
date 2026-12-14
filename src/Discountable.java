/**
 * Interface defining a discount strategy for calculating a discounted total.
 */
public interface Discountable {
    /**
     * Applies a discount rule to the given total amount.
     *
     * @param totalAmount original order total in THB
     * @return net total after discount in THB
     */
    double applyDiscount(double totalAmount);
}
