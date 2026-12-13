package com.skniro.industrial_elixir.fluid;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.client.particle.MapleParticleTypes;
import com.skniro.industrial_elixir.world.gamerules.MapleGameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.fluids.FluidType;

public class MapleHotSpringFluid extends FlowingFluid {
    public MapleHotSpringFluid() {
        super(Fluid.Properties.of()
                .bucketItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "hot_spring_bucket")))
                .soundEvent(SoundEvents.BUCKET_FILL)
                .explosionResistance(100.0F)
                .drag(0.8F)
                .fogType(FogType.WATER)
                .pathfindable());
    }

    @Override
    public FluidType getFluidType() {
        return MapleFluidTypes.HOT_SPRING_TYPE.get();
    }

    @Override
    protected boolean canConvertToSource(ServerLevel world) {
        return world.getGameRules().get(MapleGameRules.HOT_SPRING_SOURCE_CONVERSION.get());
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
        Block.dropResources(state, world, pos, blockEntity);
    }

    @Override
    public void animateTick(Level world, BlockPos pos, FluidState state, RandomSource random) {
        if (!state.isSource() && !state.isFalling()) {
            if (random.nextInt(64) == 0) {
                world.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.WATER_AMBIENT,
                        SoundSource.BLOCKS, random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
            }
        } else if (random.nextInt(10) == 0) {
            world.addParticle(net.minecraft.core.particles.ParticleTypes.UNDERWATER,
                    pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
        }
        if (random.nextFloat() < 0.07F) {
            world.addParticle(MapleParticleTypes.HOT_SPRING.get(), pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(), 0.0, 0.03, 0.0);
        }
    }

    @Override
    protected int getSlopeFindDistance(LevelReader world) {
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader world) {
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader world) {
        return 5;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter world, BlockPos pos, FluidState replacement, Direction direction) {
        return false;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return IndustrialElixirFluidBlocks.Hot_Spring_BLOCK.get().defaultBlockState()
                .setValue(BlockStateProperties.LEVEL, getLegacyLevel(state));
    }
}
