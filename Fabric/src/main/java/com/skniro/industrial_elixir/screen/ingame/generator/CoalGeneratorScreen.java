package com.skniro.industrial_elixir.screen.ingame.generator;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.screen.handler.generator.CoalGeneratorScreenHandler;
import com.skniro.industrial_elixir.util.MouseUtil;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import java.util.List;
import java.util.Optional;

public class CoalGeneratorScreen extends AbstractContainerScreen<CoalGeneratorScreenHandler> {
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "textures/gui/container/guichargepadblock.png");
    private static final Identifier LIT_PROGRESS_TEXTURE = Identifier.parse("container/furnace/lit_progress");

    public CoalGeneratorScreen(CoalGeneratorScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        // Center title
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    public List<Component> getTooltips() {
        return List.of(Component.literal(menu.blockEntity.energyContainer.getSideStorage(null).getAmount()+" / "+ menu.blockEntity.energyContainer.getSideStorage(null).getCapacity()+" EP"));
    }

    private void renderEnergyAreaTooltips(GuiGraphicsExtractor context, int pMouseX, int pMouseY, int x, int y) {
        if(isMouseAboveArea(pMouseX, pMouseY, x, y, 76, 36, 31, 16)) {
            context.setTooltipForNextFrame(Screens.getFont(this), getTooltips(),
                    Optional.empty(), pMouseX, pMouseY);
        }
    }

    private void renderEnergyArea(GuiGraphicsExtractor context, int x, int y) {
        context.blit(GuiPipeline.TEXTURED, GUI_TEXTURE, x + 76, y + 34, 176, 14, getScaledEnergyHeight(), 16,256,256);
    }

    public int getScaledEnergyHeight() {
        long energy = menu.blockEntity.energyContainer.amount;
        long capacity = menu.blockEntity.energyContainer.getCapacity();
        int energyBarSize = 31;

        return Math.toIntExact(capacity != 0 && energy != 0 ? energy * energyBarSize / capacity : 0);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor context) {

        int mouseX = context.mouseX();

        int mouseY = context.mouseY();
        context.text(this.font, this.title, this.titleLabelX, this.titleLabelY, -12566464, false);
        context.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
        renderEnergyAreaTooltips(context, mouseX, mouseY, leftPos, topPos);
    }

    @Override
       public void extractBackground(GuiGraphicsExtractor context) {

           int mouseX = context.mouseX();

           int mouseY = context.mouseY();

           float partialTicks = context.partialTicks();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        context.blit(GuiPipeline.TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight,256,256);

        renderBurnProgress(context, x, y);
        renderEnergyArea(context, x, y);
    }

    private void renderBurnProgress(GuiGraphicsExtractor context, int x, int y) {
        if(menu.isBurning()) {
            int l = Mth.ceil(this.menu.getFuelProgress() * 13.0f) + 1;
            context.blitSprite(GuiPipeline.TEXTURED, LIT_PROGRESS_TEXTURE, 14, 14, 0, 14 - l, x + 80, y + 18 + 14 - l, 14, l);
        }
    }

    @Override
   public void extractRenderState(GuiGraphicsExtractor context) {

       int mouseX = context.mouseX();

       int mouseY = context.mouseY();

       float delta = context.partialTicks();
        super.extractRenderState(context);
    }

    private boolean isMouseAboveArea(int pMouseX, int pMouseY, int x, int y, int offsetX, int offsetY, int width, int height) {
        return MouseUtil.isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, width, height);
    }
}