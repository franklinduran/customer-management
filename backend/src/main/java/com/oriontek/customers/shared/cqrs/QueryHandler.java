package com.oriontek.customers.shared.cqrs;

import com.oriontek.customers.shared.result.Result;

public interface QueryHandler<Q extends Query<R>, R> {

    Result<R> handle(Q query);
}
