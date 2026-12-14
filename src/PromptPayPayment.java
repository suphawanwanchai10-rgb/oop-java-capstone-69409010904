/**
 * PromptPay QR payment channel simulating QR transfer amount verification.
 */
public class PromptPayPayment extends PaymentMethod {
    private final String promptPayId;
    private final double transferredAmount;

    public PromptPayPayment(String paymentId, String promptPayId, double transferredAmount) {
        super(paymentId);
        this.promptPayId = promptPayId;
        this.transferredAmount = Math.max(0.0, transferredAmount);
    }

    public String getPromptPayId() {
        return promptPayId;
    }

    public double getTransferredAmount() {
        return transferredAmount;
    }

    @Override
    public String getMethodName() {
        return "PromptPay QR";
    }

    @Override
    public boolean processPayment() throws InsufficientPaymentException {
        System.out.printf("[PromptPay QR | %s] บัญชี: %s | ยอดที่ต้องโอน: %.2f บาท | ยอดโอนจาก QR: %.2f บาท%n",
            paymentId, promptPayId, amount, transferredAmount);

        if (amount <= 0) {
            throw new InsufficientPaymentException("ยอดที่ต้องชำระต้องมากกว่า 0 บาท");
        }
        if (transferredAmount < amount) {
            throw new InsufficientPaymentException(
                String.format("ยอดโอน PromptPay QR ไม่ครบ (ขาดอีก %.2f บาท)", amount - transferredAmount)
            );
        }

        System.out.println("-> ตรวจสอบยอดโอน PromptPay QR สำเร็จ!");
        return true;
    }
}
