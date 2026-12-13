package com.skniro.industrial_elixir.api.transfer.transaction;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

/** Helper that keeps per-depth snapshots of some state so a transaction can roll it back. */
public abstract class SnapshotJournal<T> {
    private static final Object NO_SNAPSHOT = new Object();
    private final ArrayList<T> snapshots = new ArrayList<>();
    @Nullable
    private T originalState = null;

    protected abstract T createSnapshot();

    protected abstract void revertToSnapshot(T snapshot);

    protected void releaseSnapshot(T snapshot) {
    }

    /** Called once after the outermost transaction that touched this journal was committed. */
    protected void onRootCommit(T originalState) {
    }

    @SuppressWarnings("unchecked")
    public void updateSnapshots(TransactionContext context) {
        int depth = context.depth();
        snapshots.ensureCapacity(depth + 1);
        for (int i = snapshots.size(); i <= depth; i++) {
            snapshots.add((T) NO_SNAPSHOT);
        }
        if (snapshots.get(depth) == NO_SNAPSHOT) {
            snapshots.set(depth, createSnapshot());
            Transaction transaction = (Transaction) context;
            transaction.validateOpen();
            transaction.journalsToClose.add(this);
        }
    }

    @SuppressWarnings("unchecked")
    void onClose(Transaction transaction, boolean aborted) {
        int depth = transaction.depth();
        T snapshot = snapshots.remove(depth);
        if (aborted) {
            revertToSnapshot(snapshot);
            releaseSnapshot(snapshot);
        } else if (depth <= 0) {
            if (originalState == null) {
                originalState = snapshot;
                transaction.rootCommitQueue().add(this);
            } else {
                releaseSnapshot(snapshot);
            }
        } else if (snapshots.get(depth - 1) == NO_SNAPSHOT) {
            snapshots.set(depth - 1, snapshot);
            transaction.openTransactionAt(depth - 1).journalsToClose.add(this);
        } else {
            releaseSnapshot(snapshot);
        }
    }

    void callOnRootCommit() {
        T state = this.originalState;
        this.originalState = null;
        onRootCommit(state);
        releaseSnapshot(state);
    }
}
