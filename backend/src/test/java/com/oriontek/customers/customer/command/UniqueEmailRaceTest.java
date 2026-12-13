package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.cqrs.Mediator;
import com.oriontek.customers.shared.result.Result;
import com.oriontek.customers.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;

class UniqueEmailRaceTest extends IntegrationTest {

    @MockitoSpyBean
    private CustomerRepository customers;

    @Autowired
    private Mediator mediator;

    @Test
    void reportsDuplicateEmailOnCreateWhenTheExistenceCheckMissesIt() {
        create("ana@example.com");
        doReturn(false).when(customers).existsByEmail(anyString());

        Result<Long> duplicate = mediator.send(new CreateCustomer("Ana Copy", "ana@example.com", null, List.of()));

        assertThat(duplicate.isFailure()).isTrue();
        assertThat(duplicate.error().code()).isEqualTo("EMAIL_ALREADY_EXISTS");
        assertThat(customerCount()).isOne();
        assertThat(outboxCount()).isOne();
    }

    @Test
    void reportsDuplicateEmailOnUpdateWhenTheExistenceCheckMissesIt() {
        create("ana@example.com");
        long luisId = create("luis@example.com");
        doReturn(false).when(customers).existsByEmailAndIdNot(anyString(), any());

        Result<Void> duplicate = mediator.send(new UpdateCustomer(luisId, "Luis", "ana@example.com", null));

        assertThat(duplicate.isFailure()).isTrue();
        assertThat(duplicate.error().code()).isEqualTo("EMAIL_ALREADY_EXISTS");
        assertThat(jdbc.sql("select email from customers where id = ?").param(luisId).query(String.class).single())
                .isEqualTo("luis@example.com");
    }

    private long create(String email) {
        return mediator.send(new CreateCustomer("Customer", email, null, List.of())).data();
    }

    private long customerCount() {
        return jdbc.sql("select count(*) from customers").query(Long.class).single();
    }

    private long outboxCount() {
        return jdbc.sql("select count(*) from outbox_messages").query(Long.class).single();
    }
}
