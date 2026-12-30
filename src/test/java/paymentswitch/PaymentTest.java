package paymentswitch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void movesFromReceivedToSentToApproved() {
        Payment payment = Payment.received("key-1", 50_000)
                .moveTo(PaymentStatus.SENT)
                .moveTo(PaymentStatus.APPROVED);

        assertEquals(PaymentStatus.APPROVED, payment.status());
    }

    @Test
    void cannotBeApprovedBeforeItIsSent() {
        Payment payment = Payment.received("key-1", 50_000);

        assertThrows(IllegalStateException.class, () -> payment.moveTo(PaymentStatus.APPROVED));
    }

    @Test
    void aDeclinedPaymentCannotBecomeApproved() {
        Payment declined = Payment.received("key-1", 50_000)
                .moveTo(PaymentStatus.SENT)
                .moveTo(PaymentStatus.DECLINED);

        assertThrows(IllegalStateException.class, () -> declined.moveTo(PaymentStatus.APPROVED));
    }

    @Test
    void rejectsAZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> Payment.received("key-1", 0));
    }
}
