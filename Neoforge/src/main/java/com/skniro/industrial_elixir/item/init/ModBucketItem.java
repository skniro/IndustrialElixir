package com.skniro.industrial_elixir.item.init;

import com.skniro.industrial_elixir.block.init.ModStairBlock;
import com.skniro.industrial_elixir.fluid.IndustrialElixirFluids;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.jspecify.annotations.Nullable;

public class ModBucketItem extends Item implements DispensibleContainerItem {
    private final Fluid content;

    public ModBucketItem(final Fluid content, final Item.Properties properties) {
        super(properties);
        this.content = content;
    }

    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, this.content == Fluids.EMPTY ? net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY : net.minecraft.world.level.ClipContext.Fluid.NONE);
        if (hitResult.getType() == Type.MISS) {
            return InteractionResult.PASS;
        } else if (hitResult.getType() != Type.BLOCK) {
            return InteractionResult.PASS;
        } else {
            BlockPos pos = hitResult.getBlockPos();
            Direction direction = hitResult.getDirection();
            BlockPos directionOffsetPos = pos.relative(direction);
            if (level.mayInteract(player, pos) && player.mayUseItemAt(directionOffsetPos, direction, itemStack)) {
                if (this.content == Fluids.EMPTY) {
                    BlockState blockState = level.getBlockState(pos);
                    Block var15 = blockState.getBlock();
                    if (var15 instanceof BucketPickup) {
                        BucketPickup bucketPickupBlock = (BucketPickup)var15;
                        ItemStack taken = bucketPickupBlock.pickupBlock(player, level, pos, blockState);
                        if (!taken.isEmpty()) {
                            player.awardStat(Stats.ITEM_USED.get(this));
                            bucketPickupBlock.getPickupSound().ifPresent((soundEvent) -> player.playSound(soundEvent, 1.0F, 1.0F));
                            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                            ItemStack result = ItemUtils.createFilledResult(itemStack, player, taken);
                            if (!level.isClientSide()) {
                                CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer)player, taken);
                            }

                            return InteractionResult.SUCCESS.heldItemTransformedTo(result);
                        }
                    }

                    return InteractionResult.FAIL;
                } else {
                    BlockState clicked = level.getBlockState(pos);
                    BlockPos placePos = clicked.getBlock() instanceof ModStairBlock && this.content == IndustrialElixirFluids.STILL_Hot_Spring ? pos : directionOffsetPos;
                    if (this.emptyContents(player, level, placePos, hitResult)) {
                        this.checkExtraContent(player, level, itemStack, placePos);
                        if (player instanceof ServerPlayer) {
                            CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)player, placePos, itemStack);
                        }

                        player.awardStat(Stats.ITEM_USED.get(this));
                        ItemStack emptyResult = ItemUtils.createFilledResult(itemStack, player, getEmptySuccessItem(itemStack, player));
                        return InteractionResult.SUCCESS.heldItemTransformedTo(emptyResult);
                    } else {
                        return InteractionResult.FAIL;
                    }
                }
            } else {
                return InteractionResult.FAIL;
            }
        }
    }

    public static ItemStack getEmptySuccessItem(final ItemStack itemStack, final Player player) {
        return !player.hasInfiniteMaterials() ? new ItemStack(Items.BUCKET) : itemStack;
    }

    public void checkExtraContent(final @Nullable LivingEntity user, final Level level, final ItemStack itemStack, final BlockPos pos) {
    }

    public boolean emptyContents(final @Nullable LivingEntity user, final Level level, final BlockPos pos, final @Nullable BlockHitResult hitResult) {
        Fluid var6 = this.content;
        BlockState blockState = level.getBlockState(pos);
        if (!(var6 instanceof FlowingFluid flowingFluid)) {
            return false;
        } else {
            Block block;
            boolean mayReplace;
            boolean shiftKeyDown;
            boolean var10000;
            label106: {
                block = blockState.getBlock();
                mayReplace = blockState.canBeReplaced(this.content);
                shiftKeyDown = user != null && user.isShiftKeyDown();
                if (!mayReplace) {
                    label103: {
                        if (block instanceof ModStairBlock) {
                            ModStairBlock container = (ModStairBlock)block;
                            if (container.canPlaceLiquid(user, level, pos, blockState, this.content)) {
                                break label103;
                            }
                        }

                        var10000 = false;
                        break label106;
                    }
                }

                var10000 = true;
            }

            boolean placeLiquid = var10000;
            boolean canPlaceFluidInsideBlock = blockState.isAir() || placeLiquid && (!shiftKeyDown || hitResult == null);
            if (!canPlaceFluidInsideBlock) {
                return hitResult != null && this.emptyContents(user, level, hitResult.getBlockPos().relative(hitResult.getDirection()), (BlockHitResult)null);
                } else if ((Boolean)level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos) && this.content.defaultFluidState().is(FluidTags.WATER)) {
                int x = pos.getX();
                int y = pos.getY();
                int z = pos.getZ();
                RandomSource random = level.getRandom();
                level.playSound(user, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F);

                for(int i = 0; i < 8; ++i) {
                    level.addParticle(ParticleTypes.LARGE_SMOKE, (double)((float)x + random.nextFloat()), (double)((float)y + random.nextFloat()), (double)((float)z + random.nextFloat()), (double)0.0F, (double)0.0F, (double)0.0F);
                }

                return true;
            } else {
                if (block instanceof ModStairBlock) {
                    ModStairBlock container = (ModStairBlock)block;
                    if (this.content == IndustrialElixirFluids.STILL_Hot_Spring) {
                        container.placeLiquid(level, pos, blockState, flowingFluid.getSource());
                        this.playEmptySound(user, level, pos);
                        return true;
                    }
                }

                if (!level.isClientSide() && mayReplace && !blockState.liquid()) {
                    level.destroyBlock(pos, true);
                }

                if (!level.setBlock(pos, this.content.defaultFluidState().createLegacyBlock(), 11) && !blockState.getFluidState().isSource()) {
                    return false;
                } else {
                    this.playEmptySound(user, level, pos);
                    return true;
                }
            }
        }
    }

    protected void playEmptySound(final @Nullable LivingEntity user, final LevelAccessor level, final BlockPos pos) {
        SoundEvent soundEvent = this.content.defaultFluidState().is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
        level.playSound(user, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(user, GameEvent.FLUID_PLACE, pos);
    }

    public Fluid getContent() {
        return this.content;
    }
}
