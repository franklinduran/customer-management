package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerUpdated;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.oriontek.customers.customer.command.HandlerFixtures.customer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateCustomerHandlerTest {

    @Mock
    CustomerRepository customers;

    @Mock
    OutboxWriter outbox;

    @InjectMocks
    UpdateCustomerHandler handler;

    @Test
    void updatesTheDetailsAndRecordsTheEvent() {
        Customer existing = customer(1L);
        when(customers.findById(1L)).thenReturn(Optional.of(existing));
        when(customers.saveWithUniqueEmail(existing)).thenReturn(Result.ok(existing));

        Result<Void> result = handler.handle(new UpdateCustomer(1L, "Ana M.", "ANA.M@example.com", ""));

        assertThat(result.success()).isTrue();
        assertThat(existing.getName()).isEqualTo("Ana M.");
        assertThat(existing.getEmail()).isEqualTo("ana.m@example.com");
        assertThat(existing.getPhone()).isNull();
        verify(customers).existsByEmailAndIdNot("ana.m@example.com", 1L);
        verify(outbox).append(new CustomerUpdated(1L, "Ana M.", "ana.m@example.com", null));
    }

    @Test
    void failsWhenTheCustomerDoesNotExist() {
        when(customers.findById(9L)).thenReturn(Optional.empty());

        Result<Void> result = handler.handle(new UpdateCustomer(9L, "Ana", "ana@example.com", null));

        assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
        verifyNoInteractions(outbox);
    }

    @Test
    void rejectsAnEmailUsedByAnotherCustomer() {
        Customer existing = customer(1L);
        when(customers.findById(1L)).thenReturn(Optional.of(existing));
        when(customers.existsByEmailAndIdNot("luis@example.com", 1L)).thenReturn(true);

        Result<Void> result = handler.handle(new UpdateCustomer(1L, "Ana", "Luis@example.com", null));

        assertThat(result.error()).isEqualTo(CustomerErrors.emailAlreadyExists("luis@example.com"));
        assertThat(existing.getEmail()).isEqualTo("ana@example.com");
        verify(customers, never()).saveWithUniqueEmail(any());
        verifyNoInteractions(outbox);
    }
}
