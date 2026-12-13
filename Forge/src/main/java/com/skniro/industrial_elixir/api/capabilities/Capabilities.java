package com.skniro.industrial_elixir.api.capabilities;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.api.transfer.ResourceHandler;
import com.skniro.industrial_elixir.api.transfer.access.ItemAccess;
import com.skniro.industrial_elixir.api.transfer.fluid.FluidResource;
import com.skniro.industrial_elixir.api.transfer.item.ItemResource;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/** Built in capabilities, mirrors the layout of the NeoForge ones so the mod code can stay the same. */
public final class Capabilities {
    private Capabilities() {}

    public static final class Item {
        public static final BlockCapability<ResourceHandler<ItemResource>, @Nullable Direction> BLOCK = BlockCapability.createSided(
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "item_handler"), ResourceHandler.<ItemResource>asClass());
        public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM = ItemCapability.create(
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "item_handler_item"), ResourceHandler.<ItemResource>asClass(), ItemAccess.class);
    }

    public static final class Fluid {
        public static final BlockCapability<ResourceHandler<FluidResource>, @Nullable Direction> BLOCK = BlockCapability.createSided(
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "fluid_handler"), ResourceHandler.<FluidResource>asClass());
        public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM = ItemCapability.create(
                Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "fluid_handler_item"), ResourceHandler.<FluidResource>asClass(), ItemAccess.class);
    }
}
