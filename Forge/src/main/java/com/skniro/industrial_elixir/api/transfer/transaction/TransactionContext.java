package com.skniro.industrial_elixir.api.transfer.transaction;

/** An open transaction that storage operations can be part of. */
public interface TransactionContext {
    /** Depth of this transaction, 0 for a root transaction. */
    int depth();
}
