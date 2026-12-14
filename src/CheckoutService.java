/**
 * Coordinates order checkout using Polymorphism (Discountable + PaymentMethod)
 * and persists completed transactions via FileStorageService.
 */
public class CheckoutService {
    /**
     * Checks out the given OrderCart using any Discountable strategy and PaymentMethod channel.
     *
     * @param cart         active customer cart
     * @param discount     discount strategy (may be null for full price)
     * @param payment      payment channel
     * @param storage      FileStorageService for logging completed sales (optional)
     * @param salesLogPath path to sales history log file
     * @throws InvalidOrderException        if cart is null/empty or payment method is missing
     * @throws InsufficientPaymentException if payment processing fails
     */
    public void checkout(OrderCart cart, Discountable discount, PaymentMethod payment,
                         FileStorageService storage, String salesLogPath)
            throws InvalidOrderException, InsufficientPaymentException {

        if (cart == null || cart.isEmpty()) {
            throw new InvalidOrderException("ไม่สามารถชำระเงินได้: ตะกร้าสินค้าว่างเปล่า");
        }
        if (payment == null) {
            throw new InvalidOrderException("ไม่สามารถชำระเงินได้: ยังไม่ได้เลือกวิธีการชำระเงิน");
        }

        cart.printReceipt();
        double subtotal = cart.getGrandTotal();
        double netTotal = (discount != null) ? discount.applyDiscount(subtotal) : subtotal;
        System.out.printf("ยอดสุทธิหลังหักส่วนลด: %.2f บาท%n", netTotal);

        payment.setAmount(netTotal);
        boolean success = payment.processPayment();
        if (success && storage != null && salesLogPath != null) {
            storage.appendSaleRecord(salesLogPath, cart, subtotal, netTotal, payment);
        }
    }
}
