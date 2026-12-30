package paymentswitch;

public interface BankClient {

    /**
     * Asks the bank to take the money, and returns its answer.
     *
     * @throws BankTimeoutException if the bank does not answer in time
     */
    BankReply charge(Payment payment);
}
