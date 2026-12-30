package paymentswitch;

import java.util.Optional;

public interface PaymentRepository {

    /** Saves a new payment. Returns false if the key is already used. */
    boolean saveNew(Payment payment);

    /** Saves the new status of a payment that already exists. */
    void updateStatus(Payment payment);

    Optional<Payment> findByKey(String idempotencyKey);
}
