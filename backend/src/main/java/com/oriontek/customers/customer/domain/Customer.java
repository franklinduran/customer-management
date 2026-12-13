package com.oriontek.customers.customer.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;

    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    protected Customer() {}

    public Customer(String name, String email, String phone) {
        changeDetails(name, email, phone);
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    public void changeDetails(String name, String email, String phone) {
        this.name = TextNormalizer.required(name);
        this.email = TextNormalizer.email(email);
        this.phone = TextNormalizer.optional(phone);
        touch();
    }

    public Address addAddress(AddressDetails details) {
        Address address = new Address(this, details);
        addresses.add(address);
        touch();
        return address;
    }

    public Optional<Address> findAddress(Long addressId) {
        return addresses.stream().filter(address -> addressId.equals(address.getId())).findFirst();
    }

    public void removeAddress(Address address) {
        if (addresses.remove(address)) {
            touch();
        }
    }

    void touch() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }
}
