package com.oriontek.customers.shared.cqrs;

import com.oriontek.customers.shared.result.Result;

public interface CommandHandler<C extends Command<R>, R> {

    Result<R> handle(C command);
}
