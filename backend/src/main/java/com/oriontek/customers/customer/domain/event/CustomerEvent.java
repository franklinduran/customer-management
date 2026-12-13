package com.oriontek.customers.customer.domain.event;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.shared.outbox.DomainEvent;

import java.util.List;

public sealed interface CustomerEvent extends DomainEvent {

    String AGGREGATE_TYPE = "Customer";

    Long customerId();

    @Override
    default String aggregateType() {
        return AGGREGATE_TYPE;
    }

    @Override
    default Long aggregateId() {
        return customerId();
    }

    record AddressSnapshot(Long id, AddressDetails details) {

        public static AddressSnapshot of(Address address) {
            return new AddressSnapshot(address.getId(), address.details());
        }
    }

    record CustomerCreated(Long customerId, String name, String email, String phone,
                           List<AddressSnapshot> addresses) implements CustomerEvent {

        public static CustomerCreated of(Customer customer) {
            return new CustomerCreated(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone(),
                    customer.getAddresses().stream().map(AddressSnapshot::of).toList());
        }
    }

    record CustomerUpdated(Long customerId, String name, String email, String phone) implements CustomerEvent {

        public static CustomerUpdated of(Customer customer) {
            return new CustomerUpdated(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone());
        }
    }

    record CustomerDeleted(Long customerId) implements CustomerEvent {}

    record AddressAdded(Long customerId, AddressSnapshot address) implements CustomerEvent {}

    record AddressUpdated(Long customerId, AddressSnapshot address) implements CustomerEvent {}

    record AddressRemoved(Long customerId, Long addressId) implements CustomerEvent {}
}
