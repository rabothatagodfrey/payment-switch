package paymentswitch;

public class PaymentSwitch {

    private final PaymentRepository payments;
    private final BankClient bank;

    public PaymentSwitch(PaymentRepository payments, BankClient bank) {
        this.payments = payments;
        this.bank = bank;
    }

    public Payment pay(String idempotencyKey, long amountCents) {
        Payment payment = Payment.received(idempotencyKey, amountCents);
        boolean isNew = payments.saveNew(payment);
        if (!isNew) {
            return payments.findByKey(idempotencyKey).orElseThrow();
        }

        payment = payment.moveTo(PaymentStatus.SENT);
        payments.updateStatus(payment);

        payment = payment.moveTo(askBank(payment));
        payments.updateStatus(payment);
        return payment;
    }

    private PaymentStatus askBank(Payment payment) {
        try {
            BankReply reply = bank.charge(payment);
            return statusFor(reply);
        } catch (BankTimeoutException e) {
            // The bank may have taken the money, so we must not say DECLINED.
            return PaymentStatus.UNKNOWN;
        }
    }

    /** Turns the bank's answer into our own payment status. */
    private PaymentStatus statusFor(BankReply reply) {
        return switch (reply) {
            case APPROVED -> PaymentStatus.APPROVED;
            case DECLINED -> PaymentStatus.DECLINED;
        };
    }
}
