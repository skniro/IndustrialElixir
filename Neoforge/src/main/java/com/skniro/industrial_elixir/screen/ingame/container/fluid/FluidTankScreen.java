package com.skniro.industrial_elixir.screen.ingame.container.fluid;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.api.renderer.GuiFluidTankRenderer;
import com.skniro.industrial_elixir.screen.handler.container.fluid.FluidTankScreenHandler;
import com.skniro.industrial_elixir.util.MouseUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FluidTankScreen extends AbstractContainerScreen<FluidTankScreenHandler> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID,"textures/gui/container/container/fluidtank.png");
    private GuiFluidTankRenderer fluidRenderer;

    public FluidTankScreen(FluidTankScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        assignFluidRenderer();
    }


    private void assignFluidRenderer() {
        fluidRenderer = new GuiFluidTankRenderer(menu.blockEntity.fluidContainer.getCapacity(), true, 16, 50);
    }

    private void renderFluidTooltipArea(GuiGraphicsExtractor guiGraphics, int pMouseX, int pMouseY, int x, int y,
                                        int offsetX, int offsetY, GuiFluidTankRenderer renderer) {
        if(isMouseAboveArea(pMouseX, pMouseY, x, y, offsetX, offsetY, renderer)) {
            guiGraphics.setComponentTooltipForNextFrame(this.font, renderer.getTooltip(menu.blockEntity.fluidContainer), pMouseX, pMouseY);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {

        int xm = graphics.mouseX();

        int ym = graphics.mouseY();
        super.extractLabels(graphics);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        renderFluidTooltipArea(graphics, xm, ym, x, y, 79, 14, fluidRenderer);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {

        int mouseX = graphics.mouseX();

        int mouseY = graphics.mouseY();

        float a = graphics.partialTicks();
        super.extractBackground(graphics);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0,
                imageWidth, imageHeight, 256, 256);

        fluidRenderer.render(graphics, x + 79, y + 14, menu.blockEntity.fluidContainer);
    }

    public static boolean isMouseAboveArea(int pMouseX, int pMouseY, int x, int y, int offsetX, int offsetY, GuiFluidTankRenderer renderer) {
        return MouseUtil.isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, renderer.getWidth(), renderer.getHeight());
    }

    public static boolean isMouseAboveArea(int pMouseX, int pMouseY, int x, int y, int offsetX, int offsetY, int width, int height) {
        return MouseUtil.isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, width, height);
    }
}