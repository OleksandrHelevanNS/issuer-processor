package com.nerdysoft.issuer.authorization.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nerdysoft.issuer.authorization.TestData;
import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.AuthorizationStatus;
import com.nerdysoft.issuer.authorization.model.CheckResult;
import com.nerdysoft.issuer.authorization.model.ResponseCode;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DuplicateKeyException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
class JdbcAuthorizationRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.7-alpine");

    @Autowired
    private AuthorizationRepository repository;

    @Test
    void storesAndFindsByTransactionKey() {
        Authorization authorization = Authorization.start(TestData.request(CheckResult.PASS));
        repository.insert(authorization);
        authorization.attachCard(UUID.randomUUID(), UUID.randomUUID());
        authorization.approve("654321");

        assertThat(repository.update(authorization)).isTrue();

        Authorization found = repository.findByKey(authorization.getRequest().key()).orElseThrow();
        assertThat(found.getId()).isEqualTo(authorization.getId());
        assertThat(found.getStatus()).isEqualTo(AuthorizationStatus.APPROVED);
        assertThat(found.getResponseCode()).isEqualTo(ResponseCode.APPROVED);
        assertThat(found.getApprovalCode()).isEqualTo("654321");
        assertThat(found.getAccountId()).isEqualTo(authorization.getAccountId());
        assertThat(found.getRequest().merchant().merchantName()).isEqualTo("Silpo Kyiv");
        assertThat(found.getVersion()).isEqualTo(1);
    }

    @Test
    void sameTransactionKeyCannotBeStoredTwice() {
        Authorization first = Authorization.start(TestData.request(CheckResult.PASS));
        repository.insert(first);

        assertThatThrownBy(() -> repository.insert(Authorization.start(first.getRequest())))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void staleVersionIsNotWritten() {
        Authorization authorization = Authorization.start(TestData.request(CheckResult.PASS));
        repository.insert(authorization);
        Authorization stale = repository.findById(authorization.getId()).orElseThrow();
        authorization.decline(ResponseCode.INSUFFICIENT_FUNDS, "INSUFFICIENT_FUNDS");
        repository.update(authorization);

        stale.approve("111111");

        assertThat(repository.update(stale)).isFalse();
    }
}
