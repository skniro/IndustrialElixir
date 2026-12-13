package com.skniro.industrial_elixir.api.transfer.access;

import com.skniro.industrial_elixir.api.transfer.TransferPreconditions;
import com.skniro.industrial_elixir.api.transfer.item.ItemResource;
import com.skniro.industrial_elixir.api.transfer.transaction.Transaction;
import com.skniro.industrial_elixir.api.transfer.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Access to a single item slot that may change the stack it holds. */
public interface ItemAccess {
    /** Access to the given stack. Changes are applied to the stack in place. */
    static ItemAccess forStack(ItemStack stack) {
        if (stack.isEmpty()) throw new IllegalArgumentException("Expected stack to be non-empty.");
        return new StackItemAccess(stack);
    }

    ItemResource getResource();

    int getAmount();

    int insert(ItemResource resource, int amount, TransactionContext transaction);

    int extract(ItemResource resource, int amount, TransactionContext transaction);

    default int exchange(ItemResource newResource, int amount, @Nullable TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(newResource, amount);
        ItemResource current = getResource();
        TransferPreconditions.checkNonEmpty(current);
        try (Transaction sub = Transaction.open(transaction)) {
            int extracted = extract(current, amount, sub);
            if (extracted > 0) {
                int inserted = insert(newResource, extracted, sub);
                if (inserted == extracted) {
                    sub.commit();
                    return extracted;
                }
            }
        }
        return 0;
    }
}
