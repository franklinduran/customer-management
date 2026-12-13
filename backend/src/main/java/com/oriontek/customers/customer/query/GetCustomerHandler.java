package com.oriontek.customers.customer.query;

import com.oriontek.customers.customer.domain.CustomerErrors;
import com.oriontek.customers.shared.cqrs.QueryHandler;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class GetCustomerHandler implements QueryHandler<GetCustomer, CustomerView> {

    private final CustomerReadRepository readRepository;

    GetCustomerHandler(CustomerReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Override
    public Result<CustomerView> handle(GetCustomer query) {
        return readRepository.findById(query.customerId())
                .map(Result::ok)
                .orElseGet(() -> Result.fail(CustomerErrors.customerNotFound(query.customerId())));
    }
}
