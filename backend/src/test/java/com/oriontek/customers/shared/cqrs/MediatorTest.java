package com.oriontek.customers.shared.cqrs;

import com.oriontek.customers.shared.result.Result;
import com.oriontek.customers.shared.result.ResultError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MediatorTest {

    static final ResultError REJECTED = ResultError.conflict("REJECTED", "Rejected");

    record Rename(String name) implements Command<String> {}

    record Ping() implements Query<String> {}

    record Unknown() implements Command<Void> {}

    static class RenameHandler implements CommandHandler<Rename, String> {
        @Override
        public Result<String> handle(Rename command) {
            return command.name().isBlank() ? Result.fail(REJECTED) : Result.ok("renamed to " + command.name());
        }
    }

    static class AnotherRenameHandler implements CommandHandler<Rename, String> {
        @Override
        public Result<String> handle(Rename command) {
            return Result.ok("other");
        }
    }

    static class PingHandler implements QueryHandler<Ping, String> {
        @Override
        public Result<String> handle(Ping query) {
            return Result.ok("pong");
        }
    }

    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
    private SimpleTransactionStatus transaction;
    private Mediator mediator;

    @BeforeEach
    void setUp() {
        transaction = new SimpleTransactionStatus();
        when(transactionManager.getTransaction(any())).thenReturn(transaction);
        mediator = new Mediator(List.of(new RenameHandler()), List.of(new PingHandler()), transactionManager);
    }

    @Test
    void dispatchesACommandToItsHandlerAndCommits() {
        Result<String> result = mediator.send(new Rename("Ana"));

        assertThat(result.data()).isEqualTo("renamed to Ana");
        assertThat(transaction.isRollbackOnly()).isFalse();
        verify(transactionManager).commit(transaction);
    }

    @Test
    void rollsBackTheTransactionWhenTheCommandFails() {
        Result<String> result = mediator.send(new Rename(" "));

        assertThat(result.error()).isEqualTo(REJECTED);
        assertThat(transaction.isRollbackOnly()).isTrue();
    }

    @Test
    void runsCommandsInAReadWriteTransaction() {
        mediator.send(new Rename("Ana"));

        assertThat(capturedDefinition().isReadOnly()).isFalse();
    }

    @Test
    void runsQueriesInAReadOnlyTransaction() {
        Result<String> result = mediator.ask(new Ping());

        assertThat(result.data()).isEqualTo("pong");
        assertThat(capturedDefinition().isReadOnly()).isTrue();
    }

    @Test
    void failsForMessagesWithoutHandler() {
        assertThatThrownBy(() -> mediator.send(new Unknown()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unknown");
    }

    @Test
    void refusesTwoHandlersForTheSameMessageAtStartup() {
        var handlers = List.<CommandHandler<?, ?>>of(new RenameHandler(), new AnotherRenameHandler());

        assertThatThrownBy(() -> new Mediator(handlers, List.of(), transactionManager))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("More than one handler");
    }

    private TransactionDefinition capturedDefinition() {
        var definition = ArgumentCaptor.forClass(TransactionDefinition.class);
        verify(transactionManager).getTransaction(definition.capture());
        return definition.getValue();
    }
}
