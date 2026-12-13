package com.skniro.industrial_elixir.api.transfer.transaction;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Nestable transaction used by the storage / energy / heat APIs. Closing a transaction without
 * committing rolls back every change registered through {@link SnapshotJournal}.
 */
public final class Transaction implements AutoCloseable, TransactionContext {
    private static final ThreadLocal<Manager> MANAGERS = ThreadLocal.withInitial(Manager::new);

    /** Open a root transaction. No other transaction may be open on this thread. */
    public static Transaction openRoot() {
        return MANAGERS.get().open(null);
    }

    /** Open a nested transaction, or a root transaction if {@code parent} is null. */
    public static Transaction open(@Nullable TransactionContext parent) {
        return MANAGERS.get().open(parent);
    }

    private final Manager manager;
    private final int depth;
    private boolean open = false;
    final List<SnapshotJournal<?>> journalsToClose = new ArrayList<>();

    private Transaction(Manager manager, int depth) {
        this.manager = manager;
        this.depth = depth;
    }

    public void commit() {
        close(false);
    }

    @Override
    public void close() {
        if (open && manager.currentDepth >= depth) {
            close(true);
        }
    }

    @Override
    public int depth() {
        return depth;
    }

    void validateOpen() {
        if (!open) throw new IllegalStateException("Transaction is closed or closing.");
    }

    Queue<SnapshotJournal<?>> rootCommitQueue() {
        return manager.rootCommitQueue;
    }

    Transaction openTransactionAt(int d) {
        return manager.stack.get(d);
    }

    private void close(boolean aborted) {
        if (manager.currentDepth != depth) {
            throw new IllegalStateException("Transaction closed out of order: depth " + depth + ", current " + manager.currentDepth);
        }
        validateOpen();
        open = false;
        RuntimeException error = null;
        for (SnapshotJournal<?> journal : journalsToClose) {
            try {
                journal.onClose(this, aborted);
            } catch (RuntimeException e) {
                if (error == null) error = new RuntimeException("Exception while closing transaction journal", e);
                else error.addSuppressed(e);
            }
        }
        journalsToClose.clear();
        manager.currentDepth--;
        if (manager.currentDepth == -1) {
            error = manager.processRootCommitQueue(error);
        }
        if (error != null) throw error;
    }

    @Override
    public String toString() {
        return "Transaction[depth=" + depth + ", open=" + open + "]";
    }

    private static final class Manager {
        final List<Transaction> stack = new ArrayList<>();
        final Queue<SnapshotJournal<?>> rootCommitQueue = new ArrayDeque<>();
        int currentDepth = -1;
        boolean processing = false;

        Transaction open(@Nullable TransactionContext parent) {
            if (parent != null) {
                if (!(parent instanceof Transaction p) || currentDepth < 0 || stack.get(currentDepth) != p) {
                    throw new IllegalStateException("Parent transaction is not the current open transaction.");
                }
                p.validateOpen();
            } else if (currentDepth >= 0) {
                throw new IllegalStateException("A root transaction is already active on thread " + Thread.currentThread().getName());
            }
            currentDepth++;
            Transaction t;
            if (stack.size() == currentDepth) {
                t = new Transaction(this, currentDepth);
                stack.add(t);
            } else {
                t = stack.get(currentDepth);
            }
            t.open = true;
            return t;
        }

        RuntimeException processRootCommitQueue(@Nullable RuntimeException error) {
            if (processing) return error;
            processing = true;
            try {
                while (!rootCommitQueue.isEmpty()) {
                    SnapshotJournal<?> journal = rootCommitQueue.remove();
                    try {
                        journal.callOnRootCommit();
                    } catch (RuntimeException e) {
                        if (error == null) error = new RuntimeException("Exception in onRootCommit", e);
                        else error.addSuppressed(e);
                    }
                }
            } finally {
                processing = false;
            }
            return error;
        }
    }
}
