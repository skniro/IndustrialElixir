package com.skniro.industrial_elixir.screen.ingame.machine;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.block.GrowableOresBlocks;
import com.skniro.industrial_elixir.block.entity.machine.MetalFormerBlockEntity;
import com.skniro.industrial_elixir.networking.packet.MetalFormerStateC2SPayload;
import com.skniro.industrial_elixir.screen.ingame.widgets.StateButtonWidget;
import com.skniro.industrial_elixir.item.MapleArmorItems;
import com.skniro.industrial_elixir.screen.handler.machine.MetalFormerScreenHandler;
import com.skniro.industrial_elixir.util.MouseUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class MetalFormerBlockScreen extends AbstractContainerScreen<MetalFormerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "textures/gui/container/machine/metal_former.png");
    MetalFormerBlockEntity.MetalFormerState state = menu.blockEntity.getState();
    private MetalFormerBlockEntity.MetalFormerState lastSyncedState = state;
    private StateButtonWidget stateButton;

    public MetalFormerBlockScreen(MetalFormerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        this.state = menu.blockEntity.getState();
        this.lastSyncedState = this.state;

        this.stateButton = this.addRenderableWidget(new StateButtonWidget(this, leftPos + 71, topPos + 53, font) {
            ItemStack buttonIcon;


            @Override
            protected void initialize() {
                this.setButtonMessage();
                this.setButtonIcon();
            }

            private void setButtonMessage() {
                String translationKey = switch (state) {
                    case ROLLING -> "gui.metal_former.mode.rolling";
                    case CUTTING -> "gui.metal_former.mode.cutting";
                    case EXTRUDING -> "gui.metal_former.mode.extruding";
                    default -> "gui.metal_former.mode.error";
                };

                this.setNarrationMessage(Component.translatable(translationKey));
            }
            private void setButtonIcon() {
                switch (state) {
                    case ROLLING -> this.buttonIcon = new ItemStack(MapleArmorItems.ROLLING);
                    case CUTTING -> this.buttonIcon = new ItemStack(MapleArmorItems.CUTTING);
                    case EXTRUDING -> this.buttonIcon = new ItemStack(GrowableOresBlocks.COPPER_CABLE);
                    default -> this.buttonIcon = new ItemStack(Items.FURNACE);
                }
            }

            @Override
            protected void nextState() {
                MetalFormerBlockEntity.MetalFormerState[] values = MetalFormerBlockEntity.MetalFormerState.values();
                MetalFormerBlockScreen.this.state = values[(state.ordinal() + 1) % values.length];
                ClientPlayNetworking.send(new MetalFormerStateC2SPayload(menu.blockEntity.getBlockPos(), state.ordinal()));
                this.initialize();
            }

            @Override
            protected ItemStack getButtonIcon() {
                return buttonIcon;
            }
        });
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        MetalFormerBlockEntity.MetalFormerState blockState = menu.blockEntity.getState();
        if (blockState != this.lastSyncedState) {
            this.lastSyncedState = blockState;
            this.state = blockState;
            if (this.stateButton != null) {
                this.stateButton.refresh();
            }
        }
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        if (this.stateButton != null && this.stateButton.isMouseOver(mouseX, mouseY)) {
            return Optional.of(this.stateButton);
        }
        return super.getChildAt(mouseX, mouseY);
    }

    public List<Component> getTooltips() {
               return List.of(Component.literal(menu.blockEntity.energyContainer.getSideStorage(null).getAmount()+" / "+ menu.blockEntity.energyContainer.getSideStorage(null).getCapacity()+" EP"));
    }

    private void renderEnergyAreaTooltips(GuiGraphicsExtractor context, int pMouseX, int pMouseY, int x, int y) {
        if(isMouseAboveArea(pMouseX, pMouseY, x, y, 21, 31, 13, 16)) {
            context.setTooltipForNextFrame(Screens.getFont(this), getTooltips(),
                    Optional.empty(), pMouseX, pMouseY);
        }
    }

    private void renderEnergyArea(GuiGraphicsExtractor context, int x, int y) {
            context.blit(GuiPipeline.TEXTURED, TEXTURE, x + 21, y + 31, 176, 0, 13, menu.getScaledEnergyHeight(),256,256);
    }



    @Override
    protected void extractLabels(GuiGraphicsExtractor context) {

        int mouseX = context.mouseX();

        int mouseY = context.mouseY();
        renderEnergyAreaTooltips(context, mouseX, mouseY, leftPos, topPos);

        context.text(this.font, this.title, this.titleLabelX, this.titleLabelY, -12566464, false);
        context.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
    }

    @Override
       public void extractBackground(GuiGraphicsExtractor context) {

           int mouseX = context.mouseX();

           int mouseY = context.mouseY();

           float partialTicks = context.partialTicks();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight,256,256);
        renderProgressArrow(context, x, y);
        renderEnergyArea(context, x, y);
    }

    private void renderProgressArrow(GuiGraphicsExtractor context, int x, int y) {
        if(menu.isCrafting()) {
            context.blit(GuiPipeline.TEXTURED, TEXTURE, x + 70, y + 34, 189, 0, menu.getScaledProgress(),15,256,256);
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

