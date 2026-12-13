package com.skniro.industrial_elixir.block.entity.pipe;

import com.skniro.industrial_elixir.api.fluid.FluidConstants;
import com.skniro.industrial_elixir.block.init.pipe.PipeBlock;
import com.skniro.industrial_elixir.block.init.pipe.WoodFluidPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import com.skniro.industrial_elixir.api.capabilities.Capabilities;
import com.skniro.industrial_elixir.api.transfer.ResourceHandler;
import com.skniro.industrial_elixir.api.transfer.fluid.FluidResource;
import com.skniro.industrial_elixir.api.transfer.transaction.SnapshotJournal;
import com.skniro.industrial_elixir.api.transfer.transaction.Transaction;
import com.skniro.industrial_elixir.api.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public abstract class FluidPipeBlockEntity extends PipeBlockEntity {
    private static final int STEP = 100;
    private static final int MAX_PACKETS = 64;
    private static final int BUCKET_VOLUME_MB = FluidConstants.BUCKET / 81;
    private static final int PIPE_CAPACITY = BUCKET_VOLUME_MB * 4;
    private static final double ARRIVAL_EPSILON = 1.0E-6;
    private final List<FluidPacket> fluids = new ArrayList<>();

    private final ResourceHandler<FluidResource> fluidHandler = new PipeFluidHandler();

    protected FluidPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean isConnectable(Direction dir) {
        if (isBlocked(dir)) return false;
        BlockPos target = worldPosition.relative(dir);
        BlockEntity be = level.getBlockEntity(target);
        if (be instanceof FluidPipeBlockEntity) return true;
        var storage = Capabilities.Fluid.BLOCK.getCapability(level, target, dir.getOpposite());
        return storage != null;
    }

    protected void moveFluids(Level world, BlockPos pos) {
        boolean changed = false;
        Iterator<FluidPacket> it = fluids.iterator();

        while (it.hasNext()) {
            FluidPacket packet = it.next();

            if (packet.variant.isEmpty() || packet.amount <= 0) {
                it.remove();
                changed = true;
                continue;
            }

            if (isBlocked(packet.direction)) {
                // Direction is manually blocked - try to re-route the packet through
                // another connected side instead of leaving it stuck forever.
                if (tryRoutePacket(world, pos, packet)) {
                    changed = true;
                    if (packet.amount <= 0 || packet.variant.isEmpty()) {
                        it.remove();
                    } else {
                        packet.progress = 1.0;
                    }
                }
                continue;
            }

            packet.progress += 0.1;
            if (packet.progress + ARRIVAL_EPSILON < 1.0) continue;
            packet.progress = 1.0;

            if (tryRoutePacket(world, pos, packet)) {
                changed = true;
                // Only remove the packet when it has been fully transferred/inserted.
                if (packet.amount <= 0 || packet.variant.isEmpty()) {
                    it.remove();
                } else {
                    // Partial transfer/insert: keep the remainder in this pipe.
                    packet.progress = 1.0;
                }
            } else {
                // No path available right now; keep the packet and retry next tick.
                packet.progress = 1.0;
            }
        }

        if (changed) {
            syncToClient();
        }
    }

    protected void extractFluids(Level world, BlockPos pos) {
        if (getFluidVolume() >= PIPE_CAPACITY) return;
        if (fluids.size() >= MAX_PACKETS) return;

        // If the player has configured a preferred extract direction (via
        // right-click), only pull from that side and keep it highlighted, even
        // while the source is temporarily unavailable.
        Direction preferredDir = getActivePreferredExtractDirection(world, pos);
        if (preferredDir != null) {
            if (tryExtractFromSide(world, pos, preferredDir)) {
                onExtractDirectionChanged(preferredDir);
                return;
            }
            onExtractDirectionChanged(preferredDir);
            return;
        }

        // No preferred direction: scan all connected sides.
        for (Direction dir : Direction.values()) {
            boolean canExtract = hasOutputPath(world, pos, dir)
                    || world.getFluidState(pos.relative(dir)).isSource();
            if (!canExtract) continue;
            if (tryExtractFromSide(world, pos, dir)) {
                onExtractDirectionChanged(dir);
                return;
            }
        }
        onExtractDirectionChanged(null);
    }

    public List<PipeFluid> getFluids() {
        List<PipeFluid> result = new ArrayList<>();
        for (FluidPacket packet : fluids) {
            result.add(new PipeFluid(packet.variant, packet.amount, packet.direction, packet.progress));
        }
        return result;
    }

    /**
     * Return a Neoforge {@link ResourceHandler} that exposes this pipe's internal fluid packets
     * so adjacent blocks can insert/extract via the standard Neoforge fluid API.
     */
    public ResourceHandler<FluidResource> getFluidHandler() {
        return fluidHandler;
    }

    private int getFluidVolume() {
        int total = 0;
        for (FluidPacket packet : fluids) {
            total += packet.amount;
        }
        return total;
    }

    private boolean hasOutputPath(Level world, BlockPos pos, Direction extractDir) {
        return searchOutputPath(world, pos, extractDir, new HashSet<>());
    }

    private boolean searchOutputPath(Level world, BlockPos pos, Direction excludeDir, Set<BlockPos> visited) {
        if (!visited.add(pos)) return false;
        BlockState state = world.getBlockState(pos);
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof FluidPipeBlockEntity pipe)) return false;

        for (Direction dir : Direction.values()) {
            if (dir == excludeDir) continue;
            if (pipe.isBlocked(dir)) continue;
            if (!state.getValue(PipeBlock.PROPERTY_MAP.get(dir))) continue;

            BlockPos next = pos.relative(dir);
            if (Capabilities.Fluid.BLOCK.getCapability(world, next, dir.getOpposite()) != null) return true;
            BlockEntity nextBe = world.getBlockEntity(next);
            if (nextBe instanceof FluidPipeBlockEntity) {
                if (searchOutputPath(world, next, dir.getOpposite(), visited)) return true;
            }
        }
        return false;
    }

    /**
     * Attempt to transfer a packet out of this pipe. The packet's current direction is tried
     * first, then every other connected, non-blocked side. This lets packets be re-routed
     * around dead ends and makes the initial direction chosen when a packet was created
     * (e.g. the side opposite a water source) non-critical.
     */
    private boolean tryRoutePacket(Level world, BlockPos pos, FluidPacket packet) {
        // Try the packet's current direction first (unless manually blocked).
        if (!isBlocked(packet.direction)) {
            BlockPos target = pos.relative(packet.direction);
            if (tryMoveToNext(world, target, packet.direction, packet)) return true;
            if (tryInsert(world, target, packet.direction, packet)) return true;
        }

        // Then try every other connected, non-blocked side.
        BlockState state = world.getBlockState(pos);
        for (Direction dir : Direction.values()) {
            if (dir == packet.direction) continue;
            if (isBlocked(dir)) continue;
            if (packet.lastDirection != null && dir == packet.lastDirection.getOpposite()) continue;
            BooleanProperty property = PipeBlock.PROPERTY_MAP.get(dir);
            if (property == null || !state.getValue(property)) continue;

            BlockPos target = pos.relative(dir);
            if (tryMoveToNext(world, target, dir, packet)) return true;
            if (tryInsert(world, target, dir, packet)) return true;
        }
        return false;
    }

    private boolean tryMoveToNext(Level world, BlockPos pos, Direction moveDir, FluidPacket packet) {
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof FluidPipeBlockEntity pipe)) return false;
        if (be instanceof WoodFluidPipeBlockEntity) return false;
        if (pipe.fluids.size() >= MAX_PACKETS) return false;
        int available = PIPE_CAPACITY - pipe.getFluidVolume();
        if (available <= 0) return false;
        int moveAmount = Math.min(packet.amount, available);
        if (moveAmount <= 0) return false;
        Direction newDir = getNextDirection(world, pos, moveDir);
        FluidPacket moved = new FluidPacket(packet.variant, moveAmount, newDir);
        moved.lastDirection = moveDir;
        pipe.fluids.add(moved);
        packet.amount -= moveAmount;
        if (packet.amount <= 0) {
            packet.amount = 0;
            packet.variant = FluidResource.EMPTY;
        }
        pipe.syncToClient();
        return true;
    }

    private Direction getNextDirection(Level world, BlockPos pos, Direction moveDir) {
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof FluidPipeBlockEntity pipe)) {
            return moveDir.getOpposite();
        }
        List<Direction> possible = new ArrayList<>();
        BlockState state = world.getBlockState(pos);
        for (Direction dir : Direction.values()) {
            if (pipe.isBlocked(dir)) continue;
            if (dir == moveDir.getOpposite()) continue;
            BooleanProperty property = PipeBlock.PROPERTY_MAP.get(dir);
            if (property != null && state.getValue(property)) possible.add(dir);
        }
        if (possible.isEmpty()) return moveDir.getOpposite();
        return possible.get(world.getRandom().nextInt(possible.size()));
    }

    private boolean tryInsert(Level world, BlockPos pos, Direction insertDir, FluidPacket packet) {
        if (isBlocked(insertDir)) return false;
        var storage = Capabilities.Fluid.BLOCK.getCapability(world, pos, insertDir.getOpposite());
        if (storage == null) return false;

        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof WoodFluidPipeBlockEntity) {
            BlockState state = world.getBlockState(pos);
            Direction pullSide = insertDir.getOpposite();
            BooleanProperty pullProp = WoodFluidPipeBlock.PULL_PROPERTY_MAP.get(pullSide);
            if (pullProp != null && state.getValue(pullProp)) return false;
        }
        int before = packet.amount;
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = storage.insert(packet.variant, before, tx);
            if (inserted <= 0) return false;
            packet.amount -= inserted;
            tx.commit();
            if (packet.amount <= 0) {
                packet.amount = 0;
                packet.variant = FluidResource.EMPTY;
            }
            syncToClient();
            return true;
        }
    }

    private boolean tryExtractFromSide(Level world, BlockPos pos, Direction dir) {
        if (isBlocked(dir)) return false;
        BlockPos targetPos = pos.relative(dir);
        var storage = Capabilities.Fluid.BLOCK.getCapability(world, targetPos, dir.getOpposite());
        if (storage != null) {
            FluidResource resource = storage.getResource(0);
            if (!resource.isEmpty()) {
                int toExtract = Math.min(STEP, PIPE_CAPACITY - getFluidVolume());
                if (toExtract > 0) {
                    try (Transaction tx = Transaction.openRoot()) {
                        int extracted = storage.extract(resource, toExtract, tx);
                        if (extracted > 0) {
                            fluids.add(new FluidPacket(resource, extracted, dir.getOpposite()));
                            tx.commit();
                            syncToClient();
                            return true;
                        }
                    }
                }
            }
            // If the adjacent storage exists but is empty (or extraction failed),
            // fall through and try to pull directly from a source fluid block.
        }

        // Fallback: pull directly from source fluid blocks (e.g. water/lava source).
        FluidState fluidState = world.getFluidState(targetPos);
        if (!fluidState.isEmpty() && fluidState.isSource()) {
            FluidResource source = FluidResource.of(fluidState.getType());
            int amount = Math.min(STEP, PIPE_CAPACITY - getFluidVolume());
            if (amount <= 0) return false;
            fluids.add(new FluidPacket(source, amount, dir.getOpposite()));
            syncToClient();
            return true;
        }

        return false;
    }

    /**
     * Neoforge {@link ResourceHandler} that wraps the pipe's fluid packets.
     */
    private class PipeFluidHandler extends SnapshotJournal<List<FluidPacket>> implements ResourceHandler<FluidResource> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return getFluidVolume() < PIPE_CAPACITY && fluids.size() < MAX_PACKETS;
        }

        @Override
        public FluidResource getResource(int index) {
            for (FluidPacket packet : fluids) {
                if (!packet.variant.isEmpty() && packet.amount > 0) {
                    return packet.variant;
                }
            }
            return FluidResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            long total = 0;
            for (FluidPacket packet : fluids) {
                total += packet.amount;
            }
            return total;
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return PIPE_CAPACITY;
        }

        @Override
        public int insert(FluidResource resource, int maxAmount, TransactionContext transaction) {
            int volume = getFluidVolume();
            if (volume >= PIPE_CAPACITY || fluids.size() >= MAX_PACKETS) return 0;
            int toInsert = Math.min(maxAmount, PIPE_CAPACITY - volume);
            if (toInsert <= 0) return 0;

            // Try to merge into an existing matching packet first
            for (FluidPacket packet : fluids) {
                if (packet.variant.equals(resource)) {
                    int added = Math.min(toInsert, PIPE_CAPACITY - getFluidVolume());
                    if (added <= 0) return 0;
                    updateSnapshots(transaction);
                    packet.amount += added;
                    return added;
                }
            }

            // New packet - the incoming direction is unknown, so lastDirection is
            // null. This lets tryRoutePacket send it out through any connected side.
            updateSnapshots(transaction);
            FluidPacket newPacket = new FluidPacket(resource, toInsert, Direction.NORTH);
            newPacket.lastDirection = null;
            fluids.add(newPacket);
            return toInsert;
        }

        @Override
        public int insert(int index, FluidResource resource, int maxAmount, TransactionContext transaction) {
            return insert(resource, maxAmount, transaction);
        }

        @Override
        public int extract(FluidResource resource, int maxAmount, TransactionContext transaction) {
            for (FluidPacket packet : fluids) {
                if (packet.variant.equals(resource)) {
                    int toExtract = Math.min(maxAmount, packet.amount);
                    if (toExtract <= 0) return 0;
                    updateSnapshots(transaction);
                    packet.amount -= toExtract;
                    if (packet.amount <= 0) {
                        fluids.remove(packet);
                    }
                    return toExtract;
                }
            }
            return 0;
        }

        @Override
        public int extract(int index, FluidResource resource, int maxAmount, TransactionContext transaction) {
            return extract(resource, maxAmount, transaction);
        }

        @Override
        protected List<FluidPacket> createSnapshot() {
            List<FluidPacket> copy = new ArrayList<>(fluids.size());
            for (FluidPacket p : fluids) {
                FluidPacket c = new FluidPacket(p.variant, p.amount, p.direction);
                c.lastDirection = p.lastDirection;
                c.progress = p.progress;
                copy.add(c);
            }
            return copy;
        }

        @Override
        protected void revertToSnapshot(List<FluidPacket> snapshot) {
            fluids.clear();
            fluids.addAll(snapshot);
        }

        @Override
        protected void onRootCommit(List<FluidPacket> snapshot) {
            syncToClient();
        }
    }

    private static final class FluidPacket {
        FluidResource variant;
        int amount;
        Direction direction;
        Direction lastDirection;
        double progress;

        FluidPacket(FluidResource variant, int amount, Direction direction) {
            this.variant = variant;
            this.amount = amount;
            this.direction = direction;
            this.lastDirection = direction;
            this.progress = 0.0;
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput nbt) {
        super.loadAdditional(nbt);
        fluids.clear();
        int count = Math.min(nbt.getIntOr("pipe.fluid_count", 0), MAX_PACKETS);
        for (int i = 0; i < count; i++) {
            FluidResource variant = nbt.read("pipe.variant_" + i, FluidResource.CODEC).orElse(FluidResource.EMPTY);
            int amount = nbt.getIntOr("pipe.amt_" + i, 0);
            int dirId = nbt.getIntOr("pipe.dir_" + i, -1);
            int lastDirId = nbt.getIntOr("pipe.ldir_" + i, -1);
            int progress = nbt.getIntOr("pipe.prog_" + i, 0);
            if (variant.isEmpty() || dirId < 0 || amount <= 0) continue;
            Direction dir = Direction.from3DDataValue(dirId);
            if (dir == null) continue;
            FluidPacket packet = new FluidPacket(variant, amount, dir);
            packet.progress = progress / 1000.0;
            packet.lastDirection = lastDirId >= 0 ? Direction.from3DDataValue(lastDirId) : null;
            if (packet.lastDirection == null && lastDirId >= 0) packet.lastDirection = dir;
            fluids.add(packet);
        }
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput nbt) {
        super.saveAdditional(nbt);
        int count = Math.min(fluids.size(), MAX_PACKETS);
        nbt.putInt("pipe.fluid_count", count);

        for (int i = 0; i < count; i++) {
            FluidPacket packet = fluids.get(i);
            nbt.store("pipe.variant_" + i, FluidResource.CODEC, packet.variant);
            nbt.putInt("pipe.amt_" + i, packet.amount);
            nbt.putInt("pipe.dir_" + i, packet.direction.get3DDataValue());
            nbt.putInt("pipe.ldir_" + i, packet.lastDirection != null ? packet.lastDirection.get3DDataValue() : -1);
            nbt.putInt("pipe.prog_" + i, (int) Math.round(packet.progress * 1000.0));
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }

    private void syncToClient() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static final class PipeFluid {
        public final FluidResource variant;
        public final long amount;
        public final Direction direction;
        public final double progress;

        private PipeFluid(FluidResource variant, long amount, Direction direction, double progress) {
            this.variant = variant;
            this.amount = amount;
            this.direction = direction;
            this.progress = progress;
        }
    }
}
