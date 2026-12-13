package com.oriontek.customers.customer.api;

import com.oriontek.customers.customer.command.AddAddress;
import com.oriontek.customers.customer.command.CreateCustomer;
import com.oriontek.customers.customer.command.DeleteCustomer;
import com.oriontek.customers.customer.command.RemoveAddress;
import com.oriontek.customers.customer.command.UpdateAddress;
import com.oriontek.customers.customer.command.UpdateCustomer;
import com.oriontek.customers.customer.domain.AddressDetails;
import com.oriontek.customers.customer.query.AddressView;
import com.oriontek.customers.customer.query.CustomerView;
import com.oriontek.customers.customer.query.GetAddress;
import com.oriontek.customers.customer.query.GetCustomer;
import com.oriontek.customers.customer.query.ListCustomers;
import com.oriontek.customers.customer.query.PageView;
import com.oriontek.customers.shared.cqrs.Mediator;
import com.oriontek.customers.shared.result.Result;
import com.oriontek.customers.shared.web.ResultResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final Mediator mediator;

    public CustomerController(Mediator mediator) {
        this.mediator = mediator;
    }

    @GetMapping
    public ResponseEntity<Result<PageView<CustomerView>>> listCustomers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResultResponses.ok(mediator.ask(new ListCustomers(search, page, size)));
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<Result<CustomerView>> getCustomer(@PathVariable Long customerId) {
        return ResultResponses.ok(mediator.ask(new GetCustomer(customerId)));
    }

    @PostMapping
    public ResponseEntity<Result<CustomerView>> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        List<AddressDetails> addresses = request.addresses() == null
                ? List.of()
                : request.addresses().stream().map(AddressRequest::toDetails).toList();
        var command = new CreateCustomer(request.name(), request.email(), request.phone(), addresses);

        Result<CustomerView> result = mediator.send(command)
                .flatMap(customerId -> mediator.ask(new GetCustomer(customerId)));
        return ResultResponses.created(result, CustomerView::id);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<Result<CustomerView>> updateCustomer(@PathVariable Long customerId,
                                                               @Valid @RequestBody UpdateCustomerRequest request) {
        var command = new UpdateCustomer(customerId, request.name(), request.email(), request.phone());
        Result<CustomerView> result = mediator.send(command)
                .flatMap(ignored -> mediator.ask(new GetCustomer(customerId)));
        return ResultResponses.ok(result);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Result<Void>> deleteCustomer(@PathVariable Long customerId) {
        return ResultResponses.ok(mediator.send(new DeleteCustomer(customerId)));
    }

    @PostMapping("/{customerId}/addresses")
    public ResponseEntity<Result<AddressView>> addAddress(@PathVariable Long customerId,
                                                          @Valid @RequestBody AddressRequest request) {
        Result<AddressView> result = mediator.send(new AddAddress(customerId, request.toDetails()))
                .flatMap(addressId -> mediator.ask(new GetAddress(customerId, addressId)));
        return ResultResponses.created(result, AddressView::id);
    }

    @PutMapping("/{customerId}/addresses/{addressId}")
    public ResponseEntity<Result<AddressView>> updateAddress(@PathVariable Long customerId,
                                                             @PathVariable Long addressId,
                                                             @Valid @RequestBody AddressRequest request) {
        Result<AddressView> result = mediator.send(new UpdateAddress(customerId, addressId, request.toDetails()))
                .flatMap(ignored -> mediator.ask(new GetAddress(customerId, addressId)));
        return ResultResponses.ok(result);
    }

    @DeleteMapping("/{customerId}/addresses/{addressId}")
    public ResponseEntity<Result<Void>> removeAddress(@PathVariable Long customerId, @PathVariable Long addressId) {
        return ResultResponses.ok(mediator.send(new RemoveAddress(customerId, addressId)));
    }
}
