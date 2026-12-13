package com.skniro.industrial_elixir.api.transfer.access;

import com.skniro.industrial_elixir.api.transfer.item.ItemResource;
import com.skniro.industrial_elixir.api.transfer.transaction.SnapshotJournal;
import com.skniro.industrial_elixir.api.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** {@link ItemAccess} that mutates the wrapped stack in place. */
final class StackItemAccess implements ItemAccess {
    private record State(int count, DataComponentPatch patch) {}

    private final ItemStack stack;
    private final Item item;
    private final SnapshotJournal<State> journal = new SnapshotJournal<>() {
        @Override
        protected State createSnapshot() {
            return new State(stack.getCount(), stack.getComponentsPatch());
        }

        @Override
        protected void revertToSnapshot(State snapshot) {
            restorePatch(stack, snapshot.patch());
            stack.setCount(snapshot.count());
        }
    };

    private static void restorePatch(ItemStack stack, DataComponentPatch patch) {
        for (DataComponentType<?> type : List.copyOf(stack.getComponents().keySet())) {
            if (!stack.getItem().components().has(type)) {
                stack.remove(type);
            }
        }
        stack.applyComponents(stack.getItem().components());
        stack.applyComponents(patch);
    }

    StackItemAccess(ItemStack stack) {
        this.stack = stack;
        this.item = stack.getItem();
    }

    @Override
    public ItemResource getResource() {
        return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
    }

    @Override
    public int getAmount() {
        return stack.isEmpty() ? 0 : stack.getCount();
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || !resource.is(item)) return 0;
        if (stack.isEmpty()) {
            int inserted = Math.min(amount, resource.getMaxStackSize());
            journal.updateSnapshots(transaction);
            stack.setCount(inserted);
            restorePatch(stack, resource.getComponentsPatch());
            return inserted;
        }
        if (!resource.equals(getResource())) return 0;
        int inserted = Math.min(amount, stack.getMaxStackSize() - stack.getCount());
        if (inserted <= 0) return 0;
        journal.updateSnapshots(transaction);
        stack.grow(inserted);
        return inserted;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || stack.isEmpty() || !resource.equals(getResource())) return 0;
        int extracted = Math.min(amount, stack.getCount());
        journal.updateSnapshots(transaction);
        stack.shrink(extracted);
        return extracted;
    }
}
