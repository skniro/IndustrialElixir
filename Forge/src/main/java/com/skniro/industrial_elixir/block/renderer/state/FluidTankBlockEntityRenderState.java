package com.skniro.industrial_elixir.block.renderer.state;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import com.skniro.industrial_elixir.api.transfer.fluid.FluidResource;

public class FluidTankBlockEntityRenderState extends BlockEntityRenderState {
    public FluidResource fluidVariant = FluidResource.EMPTY;
    public TextureAtlasSprite fluidStillSprite;
    public TextureAtlasSprite fluidFlowSprite;
    public int fluidColor;
    public float fluidHeight;
    public int lightmapCoordinates;
    public boolean hasFluid;
}
