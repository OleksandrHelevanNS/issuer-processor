package com.nerdysoft.issuer.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import com.nerdysoft.issuer.ledger.model.Account;
import com.nerdysoft.issuer.ledger.model.HoldCommand;
import com.nerdysoft.issuer.ledger.model.HoldOutcome;
import com.nerdysoft.issuer.ledger.model.HoldResult;
import com.nerdysoft.issuer.ledger.model.HoldStatus;
import com.nerdysoft.issuer.ledger.service.LedgerService;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest(properties = "issuer.holds.expiry-check-interval=PT1H")
class LedgerServiceIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.7-alpine");

    @Autowired
    private LedgerService ledger;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void seedAccountsAreLoaded() {
        Account account = ledger.account(UUID.fromString("a0000000-0000-4000-8000-000000000001")).orElseThrow();

        assertThat(account.available()).isEqualTo(1_000_000);
    }

    @Test
    void reserveMovesMoneyIntoHold() {
        UUID account = account(10_000, "ACTIVE");

        HoldResult result = ledger.reserve(command(UUID.randomUUID(), account, 2_500));

        assertThat(result.outcome()).isEqualTo(HoldOutcome.RESERVED);
        assertThat(result.availableBalance()).isEqualTo(7_500);
        assertThat(ledger.account(account).orElseThrow().reserved()).isEqualTo(2_500);
        assertThat(ledger.holds(account)).singleElement()
                .satisfies(hold -> assertThat(hold.status()).isEqualTo(HoldStatus.ACTIVE));
    }

    @Test
    void sameAuthorizationReservesOnlyOnce() {
        UUID account = account(10_000, "ACTIVE");
        UUID authorization = UUID.randomUUID();

        HoldResult first = ledger.reserve(command(authorization, account, 1_000));
        HoldResult second = ledger.reserve(command(authorization, account, 1_000));

        assertThat(second.outcome()).isEqualTo(HoldOutcome.RESERVED);
        assertThat(second.holdId()).isEqualTo(first.holdId());
        assertThat(ledger.account(account).orElseThrow().reserved()).isEqualTo(1_000);
    }

    @Test
    void declinesWhenFundsAreInsufficient() {
        UUID account = account(1_000, "ACTIVE");

        HoldResult result = ledger.reserve(command(UUID.randomUUID(), account, 1_001));

        assertThat(result.outcome()).isEqualTo(HoldOutcome.INSUFFICIENT_FUNDS);
        assertThat(ledger.holds(account)).isEmpty();
    }

    @Test
    void declinesUnknownBlockedAndForeignCurrencyAccounts() {
        assertThat(ledger.reserve(command(UUID.randomUUID(), UUID.randomUUID(), 1)).outcome())
                .isEqualTo(HoldOutcome.ACCOUNT_NOT_FOUND);
        assertThat(ledger.reserve(command(UUID.randomUUID(), account(1_000, "BLOCKED"), 1)).outcome())
                .isEqualTo(HoldOutcome.ACCOUNT_BLOCKED);
        assertThat(ledger.reserve(new HoldCommand(UUID.randomUUID(), account(1_000, "ACTIVE"), 1, "840", null))
                .outcome()).isEqualTo(HoldOutcome.CURRENCY_MISMATCH);
    }

    @Test
    void releaseReturnsMoneyAndIsIdempotent() {
        UUID account = account(10_000, "ACTIVE");
        UUID authorization = UUID.randomUUID();
        ledger.reserve(command(authorization, account, 4_000));

        ledger.release(authorization);
        HoldResult again = ledger.release(authorization);

        assertThat(again.outcome()).isEqualTo(HoldOutcome.RELEASED);
        assertThat(ledger.account(account).orElseThrow().available()).isEqualTo(10_000);
        assertThat(ledger.holds(account)).singleElement()
                .satisfies(hold -> assertThat(hold.status()).isEqualTo(HoldStatus.RELEASED));
    }

    @Test
    void releaseThatOvertakesReserveBlocksTheLateHold() {
        UUID account = account(10_000, "ACTIVE");
        UUID authorization = UUID.randomUUID();

        ledger.release(authorization);
        HoldResult late = ledger.reserve(command(authorization, account, 4_000));

        assertThat(late.outcome()).isEqualTo(HoldOutcome.ALREADY_RELEASED);
        assertThat(ledger.account(account).orElseThrow().reserved()).isZero();
    }

    @Test
    void expiredHoldsAreReleased() {
        UUID account = account(10_000, "ACTIVE");
        UUID authorization = UUID.randomUUID();
        ledger.reserve(command(authorization, account, 3_000));
        jdbc.sql("UPDATE hold SET expires_at = now() - interval '1 minute' WHERE authorization_id = :id")
                .param("id", authorization)
                .update();

        int released = ledger.releaseExpired();

        assertThat(released).isEqualTo(1);
        assertThat(ledger.account(account).orElseThrow().reserved()).isZero();
        assertThat(ledger.holds(account)).singleElement()
                .satisfies(hold -> assertThat(hold.status()).isEqualTo(HoldStatus.EXPIRED));
    }

    @Test
    void concurrentHoldsNeverOverdrawTheAccount() throws Exception {
        UUID account = account(1_000, "ACTIVE");
        List<Callable<HoldResult>> calls = IntStream.range(0, 20)
                .<Callable<HoldResult>>mapToObj(i -> () -> ledger.reserve(command(UUID.randomUUID(), account, 100)))
                .toList();

        long reserved;
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            reserved = executor.invokeAll(calls).stream().map(LedgerServiceIT::get)
                    .filter(result -> result.outcome() == HoldOutcome.RESERVED).count();
        }

        assertThat(reserved).isEqualTo(10);
        assertThat(ledger.account(account).orElseThrow().available()).isZero();
    }

    private UUID account(long balance, String status) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO account (id, number, currency, balance, status) VALUES (:id, :number, '980', :balance,"
                        + " :status)")
                .param("id", id)
                .param("number", id.toString().substring(0, 30))
                .param("balance", balance)
                .param("status", status)
                .update();
        return id;
    }

    private static HoldCommand command(UUID authorization, UUID account, long amount) {
        return new HoldCommand(authorization, account, amount, "980", "Test merchant");
    }

    private static HoldResult get(Future<HoldResult> future) {
        try {
            return future.get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
