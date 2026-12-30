package paymentswitch;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Temporary: everything here is lost on restart. Postgres replaces it later. */
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    @Override
    public void save(Payment payment) {
        payments.put(payment.idempotencyKey(), payment);
    }

    @Override
    public Optional<Payment> findByKey(String idempotencyKey) {
        return Optional.ofNullable(payments.get(idempotencyKey));
    }
}
