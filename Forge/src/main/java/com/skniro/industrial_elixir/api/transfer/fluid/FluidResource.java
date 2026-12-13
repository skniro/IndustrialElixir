package com.skniro.industrial_elixir.api.transfer.fluid;

import com.mojang.serialization.Codec;
import com.skniro.industrial_elixir.api.transfer.resource.Resource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

/** Immutable fluid type (without an amount). */
public final class FluidResource implements Resource {
    public static final FluidResource EMPTY = new FluidResource(Fluids.EMPTY);
    public static final Codec<FluidResource> CODEC = BuiltInRegistries.FLUID.byNameCodec().xmap(FluidResource::of, FluidResource::getFluid);

    public static FluidResource of(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) return EMPTY;
        return new FluidResource(fluid);
    }

    public static FluidResource of(FluidStack stack) {
        return stack.isEmpty() ? EMPTY : of(stack.getFluid());
    }

    private final Fluid fluid;

    private FluidResource(Fluid fluid) {
        this.fluid = fluid;
    }

    public Fluid getFluid() {
        return fluid;
    }

    public Fluid value() {
        return fluid;
    }

    @Override
    public boolean isEmpty() {
        return fluid == Fluids.EMPTY;
    }

    public boolean is(Fluid other) {
        return fluid == other;
    }

    public FluidStack toStack(int amount) {
        return isEmpty() ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public Component getHoverName() {
        return isEmpty() ? Component.empty() : fluid.getFluidType().getDescription();
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || (obj instanceof FluidResource other && other.fluid == fluid);
    }

    @Override
    public int hashCode() {
        return fluid.hashCode();
    }

    @Override
    public String toString() {
        return "FluidResource[" + BuiltInRegistries.FLUID.getKey(fluid) + "]";
    }
}
