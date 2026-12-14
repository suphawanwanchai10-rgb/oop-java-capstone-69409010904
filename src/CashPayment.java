/**
 * Cash payment channel with change calculation and exception handling for insufficient cash.
 */
public class CashPayment extends PaymentMethod {
    private double cashReceived;

    public CashPayment(String paymentId, double cashReceived) {
        super(paymentId);
        this.cashReceived = Math.max(0.0, cashReceived);
    }

    public CashPayment(String paymentId, double amount, double cashReceived) {
        super(paymentId, amount);
        this.cashReceived = Math.max(0.0, cashReceived);
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(double cashReceived) {
        this.cashReceived = Math.max(0.0, cashReceived);
    }

    @Override
    public String getMethodName() {
        return "CashPayment";
    }

    @Override
    public boolean processPayment() throws InsufficientPaymentException {
        System.out.printf("[CashPayment | %s] ยอดที่ต้องชำระ: %.2f บาท | รับเงินสด: %.2f บาท%n",
            paymentId, amount, cashReceived);

        if (amount <= 0) {
            throw new InsufficientPaymentException("ยอดที่ต้องชำระต้องมากกว่า 0 บาท");
        }
        if (cashReceived < amount) {
            throw new InsufficientPaymentException(
                String.format("เงินสดไม่เพียงพอ (ขาดอีก %.2f บาท)", amount - cashReceived)
            );
        }

        double change = cashReceived - amount;
        System.out.printf("-> ชำระเงินสดสำเร็จ! เงินทอน: %.2f บาท%n", change);
        return true;
    }
}
