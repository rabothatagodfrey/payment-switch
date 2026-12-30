package paymentswitch;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** For fast tests only: everything here is lost on restart. */
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    @Override
    public boolean saveNew(Payment payment) {
        return payments.putIfAbsent(payment.idempotencyKey(), payment) == null;
    }

    @Override
    public void updateStatus(Payment payment) {
        if (payments.replace(payment.idempotencyKey(), payment) == null) {
            throw new IllegalStateException("No payment with key " + payment.idempotencyKey());
        }
    }

    @Override
    public Optional<Payment> findByKey(String idempotencyKey) {
        return Optional.ofNullable(payments.get(idempotencyKey));
    }
}
