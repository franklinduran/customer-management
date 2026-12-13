package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerDeleted;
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
class DeleteCustomerHandlerTest {

    @Mock
    CustomerRepository customers;

    @Mock
    OutboxWriter outbox;

    @InjectMocks
    DeleteCustomerHandler handler;

    @Test
    void deletesTheCustomerAndRecordsTheEvent() {
        Customer existing = customer(1L);
        when(customers.findById(1L)).thenReturn(Optional.of(existing));

        Result<Void> result = handler.handle(new DeleteCustomer(1L));

        assertThat(result.success()).isTrue();
        verify(customers).delete(existing);
        verify(outbox).append(new CustomerDeleted(1L));
    }

    @Test
    void failsWhenTheCustomerDoesNotExist() {
        when(customers.findById(9L)).thenReturn(Optional.empty());

        Result<Void> result = handler.handle(new DeleteCustomer(9L));

        assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
        verify(customers, never()).delete(any());
        verifyNoInteractions(outbox);
    }
}
