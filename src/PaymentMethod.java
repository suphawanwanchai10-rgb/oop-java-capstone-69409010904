/**
 * Abstract superclass representing a payment channel.
 * Subclasses implement processPayment() and throw InsufficientPaymentException on failure.
 */
public abstract class PaymentMethod {
    protected String paymentId;
    protected double amount;

    public PaymentMethod(String paymentId) {
        this(paymentId, 0.0);
    }

    public PaymentMethod(String paymentId, double amount) {
        this.paymentId = paymentId;
        setAmount(amount);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount < 0) {
            System.out.println("[Warning] ยอดชำระเงินต้องไม่ติดลบ จึงตั้งค่าเป็น 0.00 บาท");
            this.amount = 0.0;
            return;
        }
        this.amount = amount;
    }

    /**
     * Returns a short human-readable label for receipt logging.
     *
     * @return payment method name
     */
    public abstract String getMethodName();

    /**
     * Processes payment for the configured amount.
     *
     * @return true when payment succeeds
     * @throws InsufficientPaymentException if tendered/transferred funds are insufficient
     */
    public abstract boolean processPayment() throws InsufficientPaymentException;
}
