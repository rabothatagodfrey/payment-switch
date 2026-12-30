package paymentswitch;

/** The bank did not answer in time, so we do not know if it took the money. */
public class BankTimeoutException extends RuntimeException {

    public BankTimeoutException(String message) {
        super(message);
    }
}
