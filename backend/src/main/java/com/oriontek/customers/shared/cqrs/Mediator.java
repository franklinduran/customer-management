package com.oriontek.customers.shared.cqrs;

import com.oriontek.customers.shared.result.Result;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.ClassUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class Mediator {

    private final Map<Class<?>, CommandHandler<?, ?>> commandHandlers = new HashMap<>();
    private final Map<Class<?>, QueryHandler<?, ?>> queryHandlers = new HashMap<>();
    private final TransactionTemplate writeTransaction;
    private final TransactionTemplate readOnlyTransaction;

    public Mediator(List<CommandHandler<?, ?>> commandHandlers,
                    List<QueryHandler<?, ?>> queryHandlers,
                    PlatformTransactionManager transactionManager) {
        commandHandlers.forEach(handler -> register(this.commandHandlers, handler, CommandHandler.class));
        queryHandlers.forEach(handler -> register(this.queryHandlers, handler, QueryHandler.class));
        this.writeTransaction = new TransactionTemplate(transactionManager);
        this.readOnlyTransaction = new TransactionTemplate(transactionManager);
        this.readOnlyTransaction.setReadOnly(true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> Result<R> send(Command<R> command) {
        CommandHandler handler = lookup(commandHandlers, command.getClass());
        return writeTransaction.execute(status -> {
            Result<R> result = handler.handle(command);
            if (result.isFailure()) {
                status.setRollbackOnly();
            }
            return result;
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> Result<R> ask(Query<R> query) {
        QueryHandler handler = lookup(queryHandlers, query.getClass());
        return readOnlyTransaction.execute(status -> handler.handle(query));
    }

    private static <H> void register(Map<Class<?>, H> registry, H handler, Class<?> handlerInterface) {
        Class<?> handlerClass = ClassUtils.getUserClass(handler);
        Class<?> messageType = ResolvableType.forClass(handlerClass).as(handlerInterface).getGeneric(0).resolve();
        if (messageType == null) {
            throw new IllegalStateException("Cannot resolve the message type handled by " + handlerClass.getName());
        }
        H previous = registry.putIfAbsent(messageType, handler);
        if (previous != null) {
            throw new IllegalStateException("More than one handler registered for " + messageType.getName());
        }
    }

    private static <H> H lookup(Map<Class<?>, H> registry, Class<?> messageType) {
        H handler = registry.get(messageType);
        if (handler == null) {
            throw new IllegalStateException("No handler registered for " + messageType.getName());
        }
        return handler;
    }
}
