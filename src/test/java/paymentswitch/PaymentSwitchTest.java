package paymentswitch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentSwitchTest {

    private final PaymentRepository payments = new InMemoryPaymentRepository();

    @Test
    void savesThePaymentAsSentBeforeCallingTheBank() {
        List<PaymentStatus> savedStatusDuringCall = new ArrayList<>();
        BankClient bank = payment -> {
            savedStatusDuringCall.add(payments.findByKey(payment.idempotencyKey()).orElseThrow().status());
            return BankReply.APPROVED;
        };

        new PaymentSwitch(payments, bank).pay("key-1", 50_000);

        assertEquals(List.of(PaymentStatus.SENT), savedStatusDuringCall);
    }

    @Test
    void theSameKeyTwiceChargesTheBankOnce() {
        List<Payment> charges = new ArrayList<>();
        BankClient bank = payment -> {
            charges.add(payment);
            return BankReply.APPROVED;
        };
        PaymentSwitch paymentSwitch = new PaymentSwitch(payments, bank);

        Payment first = paymentSwitch.pay("key-1", 50_000);
        Payment second = paymentSwitch.pay("key-1", 50_000);

        assertEquals(1, charges.size(), "The customer was charged more than once");
        assertEquals(first, second);
    }

    @Test
    void aDeclineFromTheBankIsSavedAsDeclined() {
        BankClient bank = payment -> BankReply.DECLINED;

        new PaymentSwitch(payments, bank).pay("key-1", 50_000);

        assertEquals(PaymentStatus.DECLINED, savedStatus("key-1"));
    }

    @Test
    void aTimeoutIsSavedAsUnknown() {
        BankClient bank = payment -> {
            throw new BankTimeoutException("No answer");
        };

        new PaymentSwitch(payments, bank).pay("key-1", 50_000);

        assertEquals(PaymentStatus.UNKNOWN, savedStatus("key-1"));
    }

    @Test
    void payingAgainAfterATimeoutDoesNotChargeAgain() {
        List<Payment> charges = new ArrayList<>();
        BankClient bank = payment -> {
            charges.add(payment);
            throw new BankTimeoutException("No answer");
        };
        PaymentSwitch paymentSwitch = new PaymentSwitch(payments, bank);

        paymentSwitch.pay("key-1", 50_000);
        Payment second = paymentSwitch.pay("key-1", 50_000);

        assertEquals(1, charges.size(), "The customer was charged more than once");
        assertEquals(PaymentStatus.UNKNOWN, second.status());
    }

    private PaymentStatus savedStatus(String idempotencyKey) {
        return payments.findByKey(idempotencyKey).orElseThrow().status();
    }
}
