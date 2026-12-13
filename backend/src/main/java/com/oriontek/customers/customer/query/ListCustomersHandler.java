package com.oriontek.customers.customer.query;

import com.oriontek.customers.shared.cqrs.QueryHandler;
import com.oriontek.customers.shared.result.Result;
import org.springframework.stereotype.Component;

@Component
class ListCustomersHandler implements QueryHandler<ListCustomers, PageView<CustomerView>> {

    private final CustomerReadRepository readRepository;

    ListCustomersHandler(CustomerReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Override
    public Result<PageView<CustomerView>> handle(ListCustomers query) {
        long totalItems = readRepository.count(query.search());
        var items = readRepository.findPage(query.search(), query.page() * query.size(), query.size());
        return Result.ok(PageView.of(items, query.page(), query.size(), totalItems));
    }
}
