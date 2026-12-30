package paymentswitch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;

public class PostgresPaymentRepository implements PaymentRepository {

    private final DataSource database;

    public PostgresPaymentRepository(DataSource database) {
        this.database = database;
    }

    @Override
    public boolean saveNew(Payment payment) {
        String sql = """
                INSERT INTO payments (idempotency_key, amount_cents, status)
                VALUES (?, ?, ?)
                ON CONFLICT (idempotency_key) DO NOTHING
                """;
        try (Connection connection = database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, payment.idempotencyKey());
            statement.setLong(2, payment.amountCents());
            statement.setString(3, payment.status().name());
            int rowsAdded = statement.executeUpdate();
            return rowsAdded == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save the payment", e);
        }
    }

    @Override
    public void updateStatus(Payment payment) {
        String sql = "UPDATE payments SET status = ?, updated_at = now() WHERE idempotency_key = ?";
        try (Connection connection = database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, payment.status().name());
            statement.setString(2, payment.idempotencyKey());
            int rowsChanged = statement.executeUpdate();
            if (rowsChanged == 0) {
                throw new IllegalStateException("No payment with key " + payment.idempotencyKey());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update the payment", e);
        }
    }

    @Override
    public Optional<Payment> findByKey(String idempotencyKey) {
        String sql = "SELECT amount_cents, status FROM payments WHERE idempotency_key = ?";
        try (Connection connection = database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, idempotencyKey);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Payment(
                        idempotencyKey,
                        row.getLong("amount_cents"),
                        PaymentStatus.valueOf(row.getString("status"))));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the payment", e);
        }
    }
}
