package com.nerdysoft.issuer.ledger.service.impl;

import com.nerdysoft.issuer.ledger.config.HoldProperties;
import com.nerdysoft.issuer.ledger.model.Account;
import com.nerdysoft.issuer.ledger.model.AccountStatus;
import com.nerdysoft.issuer.ledger.model.Hold;
import com.nerdysoft.issuer.ledger.model.HoldCommand;
import com.nerdysoft.issuer.ledger.model.HoldOutcome;
import com.nerdysoft.issuer.ledger.model.HoldResult;
import com.nerdysoft.issuer.ledger.model.HoldStatus;
import com.nerdysoft.issuer.ledger.repository.AccountRepository;
import com.nerdysoft.issuer.ledger.repository.HoldRepository;
import com.nerdysoft.issuer.ledger.service.LedgerService;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final AccountRepository accounts;
    private final HoldRepository holds;
    private final HoldProperties properties;
    private final Clock clock;

    @Override
    @Transactional
    public HoldResult reserve(HoldCommand command) {
        Optional<Hold> existing = holds.findByAuthorizationId(command.authorizationId());
        if (existing.isPresent()) {
            return replay(existing.get());
        }
        Optional<Account> locked = accounts.lockById(command.accountId());
        if (locked.isEmpty()) {
            return HoldResult.of(HoldOutcome.ACCOUNT_NOT_FOUND);
        }
        existing = holds.findByAuthorizationId(command.authorizationId());
        if (existing.isPresent()) {
            return replay(existing.get());
        }
        Account account = locked.get();
        if (account.status() != AccountStatus.ACTIVE) {
            return HoldResult.of(HoldOutcome.ACCOUNT_BLOCKED);
        }
        if (!account.currency().equals(command.currency())) {
            return HoldResult.of(HoldOutcome.CURRENCY_MISMATCH);
        }
        if (account.available() < command.amount()) {
            return new HoldResult(HoldOutcome.INSUFFICIENT_FUNDS, null, account.available());
        }
        Instant now = clock.instant();
        Hold hold = Hold.active(command, now, now.plus(properties.ttl()));
        accounts.changeReserved(account.id(), command.amount());
        holds.insert(hold);
        log.info("Hold {} reserved {} on account {} for authorization {}", hold.id(), hold.amount(), account.id(),
                hold.authorizationId());
        return new HoldResult(HoldOutcome.RESERVED, hold.id(), account.available() - command.amount());
    }

    @Override
    @Transactional
    public HoldResult release(UUID authorizationId) {
        Instant now = clock.instant();
        Optional<Hold> found = holds.lockByAuthorizationId(authorizationId);
        if (found.isEmpty()) {
            holds.insertIfAbsent(Hold.releasedBeforeReserve(authorizationId, now));
            log.info("Authorization {} released before any hold was reserved", authorizationId);
            return HoldResult.of(HoldOutcome.RELEASED);
        }
        Hold hold = found.get();
        if (hold.status() == HoldStatus.ACTIVE) {
            close(hold, HoldStatus.RELEASED, now);
        }
        return new HoldResult(HoldOutcome.RELEASED, hold.id(), null);
    }

    @Override
    @Transactional
    public int releaseExpired() {
        Instant now = clock.instant();
        List<Hold> expired = holds.lockExpired(now, properties.expiryBatchSize());
        expired.forEach(hold -> close(hold, HoldStatus.EXPIRED, now));
        return expired.size();
    }

    @Override
    public Optional<Account> account(UUID accountId) {
        return accounts.findById(accountId);
    }

    @Override
    public List<Hold> holds(UUID accountId) {
        return holds.findByAccountId(accountId);
    }

    private void close(Hold hold, HoldStatus status, Instant now) {
        holds.close(hold.id(), status, now);
        accounts.changeReserved(hold.accountId(), -hold.amount());
        log.info("Hold {} {} for authorization {}", hold.id(), status, hold.authorizationId());
    }

    private HoldResult replay(Hold hold) {
        if (hold.status() != HoldStatus.ACTIVE) {
            return new HoldResult(HoldOutcome.ALREADY_RELEASED, hold.id(), null);
        }
        Long available = accounts.findById(hold.accountId()).map(Account::available).orElse(null);
        return new HoldResult(HoldOutcome.RESERVED, hold.id(), available);
    }
}
