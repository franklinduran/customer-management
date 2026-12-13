package com.oriontek.customers.customer.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressAdded;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressRemoved;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressSnapshot;
import com.oriontek.customers.customer.domain.event.CustomerEvent.AddressUpdated;
import com.oriontek.customers.shared.outbox.OutboxWriter;
import com.oriontek.customers.shared.result.Result;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static com.oriontek.customers.customer.command.HandlerFixtures.HOME;
import static com.oriontek.customers.customer.command.HandlerFixtures.OFFICE;
import static com.oriontek.customers.customer.command.HandlerFixtures.addressOf;
import static com.oriontek.customers.customer.command.HandlerFixtures.customer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressHandlersTest {

    @Mock
    CustomerRepository customers;

    @Mock
    OutboxWriter outbox;

    @Nested
    class AddAddressHandlerTest {

        @Test
        void addsTheAddressAndRecordsTheEventWithItsId() {
            var handler = new AddAddressHandler(customers, outbox);
            Customer existing = customer(1L);
            when(customers.findById(1L)).thenReturn(Optional.of(existing));
            doAnswer(invocation -> {
                existing.getAddresses().forEach(address -> ReflectionTestUtils.setField(address, "id", 77L));
                return null;
            }).when(customers).flush();

            Result<Long> result = handler.handle(new AddAddress(1L, HOME));

            assertThat(result.data()).isEqualTo(77L);
            assertThat(existing.getAddresses()).singleElement().extracting(Address::details).isEqualTo(HOME);
            InOrder order = inOrder(customers, outbox);
            order.verify(customers).flush();
            order.verify(outbox).append(new AddressAdded(1L, new AddressSnapshot(77L, HOME)));
        }

        @Test
        void failsWhenTheCustomerDoesNotExist() {
            var handler = new AddAddressHandler(customers, outbox);
            when(customers.findById(9L)).thenReturn(Optional.empty());

            Result<Long> result = handler.handle(new AddAddress(9L, HOME));

            assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
            verifyNoInteractions(outbox);
        }
    }

    @Nested
    class UpdateAddressHandlerTest {

        @Test
        void updatesTheAddressAndRecordsTheEvent() {
            var handler = new UpdateAddressHandler(customers, outbox);
            Customer existing = customer(1L);
            Address home = addressOf(existing, 10L, HOME);
            when(customers.findById(1L)).thenReturn(Optional.of(existing));

            Result<Void> result = handler.handle(new UpdateAddress(1L, 10L, OFFICE));

            assertThat(result.success()).isTrue();
            assertThat(home.details()).isEqualTo(OFFICE);
            verify(outbox).append(new AddressUpdated(1L, new AddressSnapshot(10L, OFFICE)));
        }

        @Test
        void failsWhenTheCustomerDoesNotExist() {
            var handler = new UpdateAddressHandler(customers, outbox);
            when(customers.findById(9L)).thenReturn(Optional.empty());

            Result<Void> result = handler.handle(new UpdateAddress(9L, 10L, OFFICE));

            assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
            verifyNoInteractions(outbox);
        }

        @Test
        void failsWhenTheAddressBelongsToNobodyOrToAnotherCustomer() {
            var handler = new UpdateAddressHandler(customers, outbox);
            Customer existing = customer(1L);
            Address home = addressOf(existing, 10L, HOME);
            when(customers.findById(1L)).thenReturn(Optional.of(existing));

            Result<Void> result = handler.handle(new UpdateAddress(1L, 99L, OFFICE));

            assertThat(result.error()).isEqualTo(CustomerErrors.addressNotFound(1L, 99L));
            assertThat(home.details()).isEqualTo(HOME);
            verifyNoInteractions(outbox);
        }
    }

    @Nested
    class RemoveAddressHandlerTest {

        @Test
        void removesTheAddressAndRecordsTheEvent() {
            var handler = new RemoveAddressHandler(customers, outbox);
            Customer existing = customer(1L);
            addressOf(existing, 10L, HOME);
            Address office = addressOf(existing, 11L, OFFICE);
            when(customers.findById(1L)).thenReturn(Optional.of(existing));

            Result<Void> result = handler.handle(new RemoveAddress(1L, 10L));

            assertThat(result.success()).isTrue();
            assertThat(existing.getAddresses()).containsExactly(office);
            verify(outbox).append(new AddressRemoved(1L, 10L));
        }

        @Test
        void failsWhenTheCustomerDoesNotExist() {
            var handler = new RemoveAddressHandler(customers, outbox);
            when(customers.findById(9L)).thenReturn(Optional.empty());

            Result<Void> result = handler.handle(new RemoveAddress(9L, 10L));

            assertThat(result.error()).isEqualTo(CustomerErrors.customerNotFound(9L));
            verifyNoInteractions(outbox);
        }

        @Test
        void failsWhenTheAddressDoesNotExist() {
            var handler = new RemoveAddressHandler(customers, outbox);
            Customer existing = customer(1L);
            addressOf(existing, 10L, HOME);
            when(customers.findById(1L)).thenReturn(Optional.of(existing));

            Result<Void> result = handler.handle(new RemoveAddress(1L, 99L));

            assertThat(result.error()).isEqualTo(CustomerErrors.addressNotFound(1L, 99L));
            assertThat(existing.getAddresses()).hasSize(1);
            verifyNoInteractions(outbox);
        }
    }
}
