package com.oriontek.customers.customer.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    private String label;
    private String street;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    protected Address() {}

    Address(Customer customer, AddressDetails details) {
        this.customer = customer;
        apply(details);
    }

    public void update(AddressDetails details) {
        apply(details);
        customer.touch();
    }

    public AddressDetails details() {
        return new AddressDetails(label, street, city, state, postalCode, country);
    }

    private void apply(AddressDetails details) {
        label = details.label();
        street = details.street();
        city = details.city();
        state = details.state();
        postalCode = details.postalCode();
        country = details.country();
    }

    public Long getId() {
        return id;
    }
}
