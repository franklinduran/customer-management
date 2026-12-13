package com.oriontek.customers.customer.query;

import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueryHandlersTest {

    private static final AddressView HOME = new AddressView(10L, "Home", "Calle 1", "Santo Domingo", null, null, "DR");
    private static final CustomerView ANA = new CustomerView(1L, "Ana", "ana@example.com", null,
            Instant.EPOCH, Instant.EPOCH, List.of(HOME));

    @Mock
    CustomerReadRepository readRepository;

    @Test
    void getCustomerReturnsTheCustomer() {
        when(readRepository.findById(1L)).thenReturn(Optional.of(ANA));

        assertThat(new GetCustomerHandler(readRepository).handle(new GetCustomer(1L))).isEqualTo(Result.ok(ANA));
    }

    @Test
    void getCustomerFailsWhenItDoesNotExist() {
        when(readRepository.findById(9L)).thenReturn(Optional.empty());

        Result<CustomerView> result = new GetCustomerHandler(readRepository).handle(new GetCustomer(9L));

        assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
    }

    @Test
    void getAddressReturnsTheAddress() {
        when(readRepository.exists(1L)).thenReturn(true);
        when(readRepository.findAddress(1L, 10L)).thenReturn(Optional.of(HOME));

        assertThat(new GetAddressHandler(readRepository).handle(new GetAddress(1L, 10L)).data()).isEqualTo(HOME);
    }

    @Test
    void getAddressTellsAMissingCustomerApartFromAMissingAddress() {
        var handler = new GetAddressHandler(readRepository);
        when(readRepository.exists(9L)).thenReturn(false);
        when(readRepository.exists(1L)).thenReturn(true);
        when(readRepository.findAddress(1L, 99L)).thenReturn(Optional.empty());

        assertThat(handler.handle(new GetAddress(9L, 10L)).error()).isEqualTo(CustomerErrors.customerNotFound(9L));
        assertThat(handler.handle(new GetAddress(1L, 99L)).error()).isEqualTo(CustomerErrors.addressNotFound(1L, 99L));
    }

    @Test
    void listCustomersTranslatesThePageIntoAnOffset() {
        when(readRepository.count("ana")).thenReturn(25L);
        when(readRepository.findPage("ana", 20, 10)).thenReturn(List.of(ANA));

        Result<PageView<CustomerView>> result =
                new ListCustomersHandler(readRepository).handle(new ListCustomers(" ana ", 2, 10));

        assertThat(result.data()).isEqualTo(new PageView<>(List.of(ANA), 2, 10, 25, 3));
        verify(readRepository).count("ana");
        verify(readRepository).findPage("ana", 20, 10);
        verifyNoMoreInteractions(readRepository);
    }
}
