CREATE INDEX ix_customers_name_lower ON customers (lower(name), id);

CREATE INDEX ix_outbox_messages_processed_at ON outbox_messages (processed_at);
