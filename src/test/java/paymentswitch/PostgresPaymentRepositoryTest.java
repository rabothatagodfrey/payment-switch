package paymentswitch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Needs Docker: starts a real, empty Postgres for these tests and removes it afterwards. */
@Testcontainers
class PostgresPaymentRepositoryTest {

    @Container
    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:17-alpine").withInitScript("schema.sql");

    private final String key = UUID.randomUUID().toString();

    @Test
    void aPaymentIsStillThereAfterARestart() {
        new PaymentSwitch(newRepository(), payment -> BankReply.APPROVED).pay(key, 50_000);

        PaymentRepository afterRestart = newRepository();

        assertEquals(
                new Payment(key, 50_000, PaymentStatus.APPROVED),
                afterRestart.findByKey(key).orElseThrow());
    }

    @Test
    void twoServersWithTheSameKeyChargeTheBankOnce() throws Exception {
        AtomicInteger charges = new AtomicInteger();
        BankClient bank = payment -> {
            charges.incrementAndGet();
            return BankReply.APPROVED;
        };
        PaymentSwitch serverA = new PaymentSwitch(newRepository(), bank);
        PaymentSwitch serverB = new PaymentSwitch(newRepository(), bank);

        List<Callable<Payment>> requests = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            requests.add(() -> serverA.pay(key, 50_000));
            requests.add(() -> serverB.pay(key, 50_000));
        }

        ExecutorService threads = Executors.newFixedThreadPool(requests.size());
        try {
            for (Future<Payment> result : threads.invokeAll(requests)) {
                result.get();
            }
        } finally {
            threads.shutdown();
        }

        assertEquals(1, charges.get(), "The customer was charged more than once");
    }

    private static PaymentRepository newRepository() {
        PGSimpleDataSource database = new PGSimpleDataSource();
        database.setUrl(POSTGRES.getJdbcUrl());
        database.setUser(POSTGRES.getUsername());
        database.setPassword(POSTGRES.getPassword());
        return new PostgresPaymentRepository(database);
    }
}
