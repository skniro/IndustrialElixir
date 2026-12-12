package com.skniro.industrial_elixir.fluid;

import com.skniro.industrial_elixir.IndustrialElixir;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;

public class IndustrialElixirFluids {
    public static FlowingFluid Fluid_UU;
    public static FlowingFluid Fluid_AIR;
    public static FlowingFluid Hot_Spring;

    public static void registerFluids() {
        Fluid_UU = Registry.register(BuiltInRegistries.FLUID,
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "fluid_uu"), new IndustrialElixirFluidUUFluid());

        Fluid_AIR = Registry.register(BuiltInRegistries.FLUID,
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "fluid_air"), new IndustrialElixirFluidAIRFluid());

        Hot_Spring = Registry.register(BuiltInRegistries.FLUID,
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "hot_spring"), new MapleHotSpringFluid());
    }
}

