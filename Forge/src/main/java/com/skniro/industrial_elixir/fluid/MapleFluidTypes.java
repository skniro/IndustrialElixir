package com.skniro.industrial_elixir.fluid;

import com.skniro.industrial_elixir.IndustrialElixir;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class MapleFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, IndustrialElixir.MOD_ID);

    public static final RegistryObject<FluidType> FLUID_UU_TYPE = register("fluid_uu",
            FluidType.Properties.create()
                    .descriptionId("block.industrial_elixir.fluid_uu")
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
            Identifier.withDefaultNamespace("block/water_still"),
            Identifier.withDefaultNamespace("block/water_flow"),
            Identifier.withDefaultNamespace("block/water_overlay"),
            0xA1BFBFBF);

    public static final RegistryObject<FluidType> FLUID_AIR_TYPE = register("fluid_air",
            FluidType.Properties.create()
                    .descriptionId("block.industrial_elixir.fluid_air")
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
            Identifier.withDefaultNamespace("block/water_still"),
            Identifier.withDefaultNamespace("block/water_flow"),
            Identifier.withDefaultNamespace("block/water_overlay"),
            0xA1C64CEB);

    public static final RegistryObject<FluidType> HOT_SPRING_TYPE = register("hot_spring",
            FluidType.Properties.create()
                    .descriptionId("fluid.industrial_elixir.hot_spring")
                    .fallDistanceModifier(0F)
                    .canExtinguish(true)
                    .canConvertToSource(true)
                    .supportsBoating(true)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
            Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "block/spring_still"),
            Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "block/spring_flow"),
            null,
            0xEDDBDBDB);

    private static RegistryObject<FluidType> register(String name, FluidType.Properties properties,
                                                      Identifier stillTexture, Identifier flowingTexture,
                                                      @Nullable Identifier overlayTexture, int tintColor) {
        return FLUID_TYPES.register(name, () -> new FluidType(properties) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override
                    public Identifier getStillTexture() {
                        return stillTexture;
                    }

                    @Override
                    public Identifier getFlowingTexture() {
                        return flowingTexture;
                    }

                    @Override
                    @Nullable
                    public Identifier getOverlayTexture() {
                        return overlayTexture;
                    }

                    @Override
                    public int getTintColor() {
                        return tintColor;
                    }
                });
            }
        });
    }

    public static void register(BusGroup modBusGroup) {
        FLUID_TYPES.register(modBusGroup);
    }
}
