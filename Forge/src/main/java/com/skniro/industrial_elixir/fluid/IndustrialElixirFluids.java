package com.skniro.industrial_elixir.fluid;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.api.Helper;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class IndustrialElixirFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID.key(), IndustrialElixir.MOD_ID);

    public static final Supplier<FlowingFluid> STILL_Fluid_UU = registerfluid("fluid_uu", IndustrialElixirFluidUUFluid::new);
    public static final Supplier<FlowingFluid> FLOWING_Fluid_UU = STILL_Fluid_UU;
    public static final Supplier<FlowingFluid> STILL_Fluid_AIR = registerfluid("fluid_air", IndustrialElixirFluidAIRFluid::new);
    public static final Supplier<FlowingFluid> FLOWING_Fluid_AIR = STILL_Fluid_AIR;
    public static final Supplier<FlowingFluid> STILL_Hot_Spring = registerfluid("hot_spring", MapleHotSpringFluid::new);
    public static final Supplier<FlowingFluid> FLOWING_Hot_Spring = STILL_Hot_Spring;


    private static <T extends Fluid> Supplier<T> registerfluid(String name, Supplier<T> fluid) {
        Supplier<T> toReturn = FLUIDS.register(name, fluid);
        return toReturn;
    }

    public static void registerFluids(BusGroup eventBus) {
        FLUIDS.register(eventBus);
    }
}

