package com.skniro.industrial_elixir.api.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Convenience wrapper for repeated queries of the same capability at the same position. */
public final class BlockCapabilityCache<T, C> {
    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
        return new BlockCapabilityCache<>(capability, level, pos, context);
    }

    private final BlockCapability<T, C> capability;
    private final ServerLevel level;
    private final BlockPos pos;
    private final C context;

    private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
        this.capability = capability;
        this.level = level;
        this.pos = pos.immutable();
        this.context = context;
    }

    @Nullable
    public T getCapability() {
        return capability.getCapability(level, pos, context);
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }
}
