package com.skniro.industrial_elixir.api.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A capability that can be queried from a block position. Providers are registered through
 * {@link RegisterCapabilitiesEvent}; a "foreign" provider can additionally bridge other mods' (Forge) capabilities.
 */
public final class BlockCapability<T, C> {
    private static final Map<Identifier, BlockCapability<?, ?>> ALL = new HashMap<>();

    public static <T> BlockCapability<T, @Nullable Direction> createSided(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public static <T, C> BlockCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        BlockCapability<T, C> cap = new BlockCapability<>(name, typeClass, contextClass);
        ALL.put(name, cap);
        return cap;
    }

    private final Identifier name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;
    private final Map<BlockEntityType<?>, List<ICapabilityProvider<? super BlockEntity, C, T>>> blockEntityProviders = new HashMap<>();
    private final Map<Block, List<IBlockCapabilityProvider<T, C>>> blockProviders = new HashMap<>();
    @Nullable
    private ForeignProvider<T, C> foreignProvider;

    private BlockCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        this.name = name;
        this.typeClass = typeClass;
        this.contextClass = contextClass;
    }

    public Identifier name() {
        return name;
    }

    public Class<T> typeClass() {
        return typeClass;
    }

    public Class<C> contextClass() {
        return contextClass;
    }

    /** Bridge used for block entities that do not have an own provider (i.e. blocks of other mods). */
    public void setForeignProvider(@Nullable ForeignProvider<T, C> provider) {
        this.foreignProvider = provider;
    }

    @SuppressWarnings("unchecked")
    <BE extends BlockEntity> void register(BlockEntityType<BE> type, ICapabilityProvider<? super BE, C, T> provider) {
        blockEntityProviders.computeIfAbsent(type, t -> new ArrayList<>()).add((ICapabilityProvider<? super BlockEntity, C, T>) (Object) provider);
    }

    void register(Block block, IBlockCapabilityProvider<T, C> provider) {
        blockProviders.computeIfAbsent(block, b -> new ArrayList<>()).add(provider);
    }

    @Nullable
    public T getCapability(Level level, BlockPos pos, C context) {
        return getCapability(level, pos, null, null, context);
    }

    @Nullable
    public T getCapability(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        if (!level.isLoaded(pos)) return null;
        if (state == null) state = level.getBlockState(pos);
        if (blockEntity == null && state.hasBlockEntity()) blockEntity = level.getBlockEntity(pos);

        List<IBlockCapabilityProvider<T, C>> blockList = blockProviders.get(state.getBlock());
        if (blockList != null) {
            for (IBlockCapabilityProvider<T, C> provider : blockList) {
                T result = provider.getCapability(level, pos, state, blockEntity, context);
                if (result != null) return result;
            }
        }
        if (blockEntity != null) {
            List<ICapabilityProvider<? super BlockEntity, C, T>> list = blockEntityProviders.get(blockEntity.getType());
            if (list != null) {
                for (ICapabilityProvider<? super BlockEntity, C, T> provider : list) {
                    T result = provider.getCapability(blockEntity, context);
                    if (result != null) return result;
                }
            }
            if (foreignProvider != null && !isOwnBlockEntity(blockEntity)) {
                return foreignProvider.get(level, pos, state, blockEntity, context);
            }
        }
        return null;
    }

    private static boolean isOwnBlockEntity(BlockEntity be) {
        return com.skniro.industrial_elixir.IndustrialElixir.MOD_ID.equals(
                net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).getNamespace());
    }

    @FunctionalInterface
    public interface ForeignProvider<T, C> {
        @Nullable
        T get(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context);
    }

    @Override
    public String toString() {
        return "BlockCapability[" + name + "]";
    }
}
