package com.skniro.industrial_elixir.api.capabilities;

import com.skniro.industrial_elixir.api.transfer.ResourceHandler;
import com.skniro.industrial_elixir.api.transfer.TransferPreconditions;
import com.skniro.industrial_elixir.api.transfer.access.ItemAccess;
import com.skniro.industrial_elixir.api.transfer.fluid.FluidResource;
import com.skniro.industrial_elixir.api.transfer.item.ItemResource;
import com.skniro.industrial_elixir.api.transfer.transaction.SnapshotJournal;
import com.skniro.industrial_elixir.api.transfer.transaction.TransactionContext;
import com.skniro.industrial_elixir.energy.api.EnergyStorage;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;

/**
 * Connects this mod's transactional capability API with standard Forge capabilities
 * ({@link ForgeCapabilities}) so vanilla buckets and other Forge mods interoperate cleanly.
 */
public final class ForgeCapabilityBridge {
    private ForgeCapabilityBridge() {}

    public static void init() {
        Capabilities.Fluid.ITEM.setForeignProvider((stack, access) ->
                FluidUtil.getFluidHandler(stack).resolve().map(h -> new ForgeFluidItemAdapter(h, access)).orElse(null));

        Capabilities.Fluid.BLOCK.setForeignProvider((level, pos, state, be, side) ->
                be.getCapability(ForgeCapabilities.FLUID_HANDLER, side).resolve().map(ForgeFluidAdapter::new).orElse(null));

        Capabilities.Item.BLOCK.setForeignProvider((level, pos, state, be, side) ->
                be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve().map(ForgeItemAdapter::new).orElse(null));

        EnergyStorage.SIDED.setForeignProvider((level, pos, state, be, side) ->
                be.getCapability(ForgeCapabilities.ENERGY, side).resolve().map(ForgeEnergyAdapter::new).orElse(null));

        EnergyStorage.ITEM.setForeignProvider((stack, access) ->
                stack.getCapability(ForgeCapabilities.ENERGY).resolve().map(ForgeEnergyAdapter::new).orElse(null));
    }

    private static final class ForgeEnergyAdapter extends SnapshotJournal<Long> implements EnergyStorage {
        private final IEnergyStorage inner;
        private long pendingDelta = 0L;

        private ForgeEnergyAdapter(IEnergyStorage inner) {
            this.inner = inner;
        }

        @Override
        public boolean supportsInsertion() {
            return inner.canReceive();
        }

        @Override
        public boolean supportsExtraction() {
            return inner.canExtract();
        }

        @Override
        public long getAmount() {
            return Math.max(0L, inner.getEnergyStored() + pendingDelta);
        }

        @Override
        public long getCapacity() {
            return inner.getMaxEnergyStored();
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            if (maxAmount <= 0 || !inner.canReceive()) return 0;
            int capped = (int) Math.min(Integer.MAX_VALUE, maxAmount);
            int accepted = inner.receiveEnergy(capped, true);
            long free = Math.max(0L, getCapacity() - getAmount());
            long inserted = Math.min(accepted, free);
            if (inserted > 0) {
                updateSnapshots(transaction);
                pendingDelta += inserted;
            }
            return inserted;
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            if (maxAmount <= 0 || !inner.canExtract()) return 0;
            int capped = (int) Math.min(Integer.MAX_VALUE, Math.min(maxAmount, getAmount()));
            int extracted = inner.extractEnergy(capped, true);
            if (extracted > 0) {
                updateSnapshots(transaction);
                pendingDelta -= extracted;
            }
            return extracted;
        }

        @Override
        protected Long createSnapshot() {
            return pendingDelta;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            pendingDelta = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            long delta = pendingDelta;
            pendingDelta = 0L;
            if (delta > 0) {
                inner.receiveEnergy((int) Math.min(Integer.MAX_VALUE, delta), false);
            } else if (delta < 0) {
                inner.extractEnergy((int) Math.min(Integer.MAX_VALUE, -delta), false);
            }
        }
    }

    private static class ForgeFluidAdapter extends SnapshotJournal<FluidDelta> implements ResourceHandler<FluidResource> {
        protected final IFluidHandler inner;
        private FluidResource pendingFluid = FluidResource.EMPTY;
        private int pendingDelta = 0;

        private ForgeFluidAdapter(IFluidHandler inner) {
            this.inner = inner;
        }

        @Override
        public int size() {
            return inner.getTanks();
        }

        @Override
        public FluidResource getResource(int index) {
            FluidStack stack = inner.getFluidInTank(index);
            if (!stack.isEmpty()) return FluidResource.of(stack);
            return index == 0 && pendingDelta > 0 ? pendingFluid : FluidResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            int stored = inner.getFluidInTank(index).getAmount();
            return index == 0 ? Math.max(0, stored + pendingDelta) : stored;
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return inner.getTankCapacity(index);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.isEmpty() || inner.isFluidValid(index, resource.toStack(1));
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return insert(resource, amount, transaction);
        }

        @Override
        public int insert(FluidResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (amount == 0) return 0;
            if (pendingDelta != 0 && !resource.equals(pendingFluid)) return 0;
            int simulated = inner.fill(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
            int inserted = Math.max(0, Math.min(amount, simulated - Math.max(0, pendingDelta)));
            if (inserted > 0) {
                updateSnapshots(transaction);
                pendingFluid = resource;
                pendingDelta += inserted;
            }
            return inserted;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return extract(resource, amount, transaction);
        }

        @Override
        public int extract(FluidResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (amount == 0) return 0;
            if (pendingDelta != 0 && !resource.equals(pendingFluid)) return 0;
            FluidStack drained = inner.drain(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
            int available = Math.max(0, drained.getAmount() + Math.min(0, pendingDelta));
            int extracted = Math.min(amount, available);
            if (extracted > 0) {
                updateSnapshots(transaction);
                pendingFluid = resource;
                pendingDelta -= extracted;
            }
            return extracted;
        }

        @Override
        protected FluidDelta createSnapshot() {
            return new FluidDelta(pendingFluid, pendingDelta);
        }

        @Override
        protected void revertToSnapshot(FluidDelta snapshot) {
            pendingFluid = snapshot.fluid();
            pendingDelta = snapshot.delta();
        }

        @Override
        protected void onRootCommit(FluidDelta originalState) {
            FluidResource fluid = pendingFluid;
            int delta = pendingDelta;
            pendingFluid = FluidResource.EMPTY;
            pendingDelta = 0;
            if (fluid.isEmpty() || delta == 0) return;
            if (delta > 0) {
                inner.fill(fluid.toStack(delta), IFluidHandler.FluidAction.EXECUTE);
            } else {
                inner.drain(fluid.toStack(-delta), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private record FluidDelta(FluidResource fluid, int delta) {}

    private static final class ForgeFluidItemAdapter extends ForgeFluidAdapter {
        private final IFluidHandlerItem itemHandler;
        private final ItemAccess access;

        private ForgeFluidItemAdapter(IFluidHandlerItem itemHandler, ItemAccess access) {
            super(itemHandler);
            this.itemHandler = itemHandler;
            this.access = access;
        }

        @Override
        protected void onRootCommit(FluidDelta originalState) {
            super.onRootCommit(originalState);
            ItemStack result = itemHandler.getContainer();
            if (!result.isEmpty()) {
                access.exchange(ItemResource.of(result), 1, null);
            }
        }
    }

    private static final class ForgeItemAdapter implements ResourceHandler<ItemResource> {
        private final IItemHandler inner;

        private ForgeItemAdapter(IItemHandler inner) {
            this.inner = inner;
        }

        @Override
        public int size() {
            return inner.getSlots();
        }

        @Override
        public ItemResource getResource(int index) {
            return ItemResource.of(inner.getStackInSlot(index));
        }

        @Override
        public long getAmountAsLong(int index) {
            return inner.getStackInSlot(index).getCount();
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return Math.min(inner.getSlotLimit(index), resource.isEmpty() ? 64 : resource.getMaxStackSize());
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.isEmpty() || inner.isItemValid(index, resource.toStack());
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (amount == 0) return 0;
            ItemStack toInsert = resource.toStack(amount);
            ItemStack remainder = inner.insertItem(index, toInsert, true);
            int inserted = amount - remainder.getCount();
            if (inserted <= 0) return 0;
            // Register a snapshot that rolls back by extracting if aborted, or is a no-op on commit.
            new ItemSlotRollbackJournal(inner, index, resource, inserted, true).updateSnapshots(transaction);
            ItemStack actualRemainder = inner.insertItem(index, resource.toStack(inserted), false);
            return inserted - actualRemainder.getCount();
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (amount == 0) return 0;
            ItemStack current = inner.getStackInSlot(index);
            if (!resource.matches(current)) return 0;
            ItemStack sim = inner.extractItem(index, amount, true);
            if (sim.isEmpty()) return 0;
            new ItemSlotRollbackJournal(inner, index, resource, sim.getCount(), false).updateSnapshots(transaction);
            return inner.extractItem(index, sim.getCount(), false).getCount();
        }
    }

    private static final class ItemSlotRollbackJournal extends SnapshotJournal<Boolean> {
        private final IItemHandler handler;
        private final int slot;
        private final ItemResource resource;
        private final int amount;
        private final boolean wasInsert;

        private ItemSlotRollbackJournal(IItemHandler handler, int slot, ItemResource resource, int amount, boolean wasInsert) {
            this.handler = handler;
            this.slot = slot;
            this.resource = resource;
            this.amount = amount;
            this.wasInsert = wasInsert;
        }

        @Override
        protected Boolean createSnapshot() {
            return Boolean.TRUE;
        }

        @Override
        protected void revertToSnapshot(Boolean snapshot) {
            if (wasInsert) {
                handler.extractItem(slot, amount, false);
            } else {
                handler.insertItem(slot, resource.toStack(amount), false);
            }
        }
    }
}
