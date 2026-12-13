package com.oriontek.customers.customer.query;

import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.shared.cqrs.QueryHandler;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class GetAddressHandler implements QueryHandler<GetAddress, AddressView> {

    private final CustomerReadRepository readRepository;

    GetAddressHandler(CustomerReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Override
    public Result<AddressView> handle(GetAddress query) {
        if (!readRepository.exists(query.customerId())) {
            return Result.fail(CustomerErrors.customerNotFound(query.customerId()));
        }
        return readRepository.findAddress(query.customerId(), query.addressId())
                .map(Result::ok)
                .orElseGet(() -> Result.fail(CustomerErrors.addressNotFound(query.customerId(), query.addressId())));
    }
}
