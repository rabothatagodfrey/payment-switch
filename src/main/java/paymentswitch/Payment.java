package paymentswitch;

/** Immutable: changing the status gives a new Payment, which must be saved to count. */
public record Payment(String idempotencyKey, long amountCents, PaymentStatus status) {

    public Payment {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be more than zero");
        }
    }

    public static Payment received(String idempotencyKey, long amountCents) {
        return new Payment(idempotencyKey, amountCents, PaymentStatus.RECEIVED);
    }

    public Payment moveTo(PaymentStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move from " + status + " to " + next);
        }
        return new Payment(idempotencyKey, amountCents, next);
    }
}
