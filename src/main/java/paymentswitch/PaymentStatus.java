package paymentswitch;

import java.util.Set;

public enum PaymentStatus {
    RECEIVED,
    SENT,
    APPROVED,
    DECLINED,
    /** The bank did not answer, so the money may or may not have moved. */
    UNKNOWN;

    public boolean canMoveTo(PaymentStatus next) {
        return allowedNext().contains(next);
    }

    private Set<PaymentStatus> allowedNext() {
        return switch (this) {
            case RECEIVED -> Set.of(SENT);
            case SENT -> Set.of(APPROVED, DECLINED, UNKNOWN);
            case UNKNOWN -> Set.of(APPROVED, DECLINED);
            case APPROVED, DECLINED -> Set.of();
        };
    }
}
