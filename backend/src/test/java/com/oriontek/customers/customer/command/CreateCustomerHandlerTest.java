package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.CustomerCreated;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static com.oriontek.customers.customer.command.HandlerFixtures.HOME;
import static com.oriontek.customers.customer.command.HandlerFixtures.OFFICE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateCustomerHandlerTest {

    @Mock
    CustomerRepository customers;

    @Mock
    OutboxWriter outbox;

    @InjectMocks
    CreateCustomerHandler handler;

    @Test
    void createsTheCustomerWithItsAddressesAndRecordsTheEvent() {
        when(customers.saveWithUniqueEmail(any())).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 42L);
            return Result.ok(saved);
        });

        Result<Long> result = handler.handle(
                new CreateCustomer("Ana Martínez", " Ana@Example.com ", null, List.of(HOME, OFFICE)));

        assertThat(result.data()).isEqualTo(42L);
        var saved = ArgumentCaptor.forClass(Customer.class);
        verify(customers).saveWithUniqueEmail(saved.capture());
        assertThat(saved.getValue().getAddresses()).hasSize(2);

        var event = ArgumentCaptor.forClass(CustomerCreated.class);
        verify(outbox).append(event.capture());
        assertThat(event.getValue().customerId()).isEqualTo(42L);
        assertThat(event.getValue().email()).isEqualTo("ana@example.com");
        assertThat(event.getValue().addresses()).hasSize(2);
    }

    @Test
    void checksTheEmailAfterNormalizingIt() {
        when(customers.existsByEmail("ana@example.com")).thenReturn(true);

        Result<Long> result = handler.handle(new CreateCustomer("Ana", "  ANA@example.com", null, List.of()));

        assertThat(result.error()).isEqualTo(CustomerErrors.emailAlreadyExists("ana@example.com"));
        verify(customers, never()).saveWithUniqueEmail(any());
        verifyNoInteractions(outbox);
    }

    @Test
    void doesNotRecordAnEventWhenTheDatabaseRejectsTheEmail() {
        var duplicate = CustomerErrors.emailAlreadyExists("ana@example.com");
        when(customers.saveWithUniqueEmail(any())).thenReturn(Result.fail(duplicate));

        Result<Long> result = handler.handle(new CreateCustomer("Ana", "ana@example.com", null, null));

        assertThat(result.error()).isEqualTo(duplicate);
        verifyNoInteractions(outbox);
    }
}
