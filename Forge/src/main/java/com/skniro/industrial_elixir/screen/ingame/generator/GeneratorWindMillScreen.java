package com.skniro.industrial_elixir.screen.ingame.generator;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.block.entity.generator.GeneratorWindMillBlockEntity;
import com.skniro.industrial_elixir.screen.handler.generator.GeneratorWindMillScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GeneratorWindMillScreen extends AbstractContainerScreen<GeneratorWindMillScreenHandler> {
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "textures/gui/container/generator/guiwindmill.png");

    public GeneratorWindMillScreen(GeneratorWindMillScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        // Center title
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    public void drawState(GuiGraphicsExtractor context) {
        GeneratorWindMillBlockEntity.GeneratorState state = menu.getState();
        Integer statey = switch (state) {
            case IDLE -> 0;
            case GENERATING -> 13;
            case DANGER -> 26;
        };
        context.blit(GuiPipeline.TEXTURED, GUI_TEXTURE, leftPos + 80, topPos + 65, 176, statey, 13, 15,256,256);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context) {

        int mouseX = context.mouseX();

        int mouseY = context.mouseY();

        float partialTicks = context.partialTicks();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        context.blit(GuiPipeline.TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight,256,256);
        drawState(context);
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {

        int mouseX = context.mouseX();

        int mouseY = context.mouseY();

        float delta = context.partialTicks();
        extractBackground(context);
        super.extractRenderState(context);
    }
}
