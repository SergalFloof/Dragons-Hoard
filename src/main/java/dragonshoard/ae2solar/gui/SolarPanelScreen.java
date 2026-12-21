package dragonshoard.ae2solar.gui;

import dragonshoard.DragonsHoard;
import dragonshoard.ae2solar.AE2SolarBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SolarPanelScreen extends AbstractContainerScreen<SolarPanelMenu> {

    private static final ResourceLocation GUI_TEXTURE =
            new ResourceLocation(DragonsHoard.MOD_ID, "textures/gui/ae2_solar_panel.png");

    public SolarPanelScreen(SolarPanelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 192;
        this.imageHeight = 168;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(GUI_TEXTURE, this.leftPos, this.topPos, 0, 0, 192, 168, 256, 256);

        int capacity = this.menu.getBufferCapacity();
        int stored = this.menu.getStoredEnergy();

        if (capacity > 0) {
            float ratio = Math.min(1.0F, Math.max(0.0F, (float) stored / capacity));
            int barWidth = Math.round(25 * ratio);
            if (barWidth > 0) {
                graphics.blit(GUI_TEXTURE, this.leftPos + 19, this.topPos + 23, 195, 0, barWidth, 12, 256, 256);
            }
        }

        int state = this.menu.getGenerationState();
        if (state == AE2SolarBlockEntity.STATE_FULL_SUN) {
            graphics.blit(GUI_TEXTURE, this.leftPos + 24, this.topPos + 42, 195, 17, 13, 13, 256, 256);
        } else if (state == AE2SolarBlockEntity.STATE_LOW_LIGHT) {
            graphics.blit(GUI_TEXTURE, this.leftPos + 24, this.topPos + 42, 210, 17, 13, 13, 256, 256);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int textColor = 0xE0E0E0;

        graphics.drawString(this.font, this.title, 40, 6, textColor, false);

        graphics.drawString(
                this.font,
                Component.translatable("dragons_hoard.gui.storage")
                        .append(" " + this.menu.getStoredEnergy() + " / " + this.menu.getBufferCapacity() + " AE"),
                55, 22, textColor, false);

        int maxOutput = Math.max(this.menu.getDayGeneration(), this.menu.getNightGeneration());
        graphics.drawString(
                this.font,
                Component.translatable("dragons_hoard.gui.maxOutput").append(" " + maxOutput + " AE/t"),
                55, 34, textColor, false);

        int currentOutput = switch (this.menu.getGenerationState()) {
            case AE2SolarBlockEntity.STATE_FULL_SUN -> this.menu.getDayGeneration();
            case AE2SolarBlockEntity.STATE_LOW_LIGHT -> this.menu.getNightGeneration();
            default -> 0;
        };

        graphics.drawString(
                this.font,
                Component.translatable("dragons_hoard.gui.output").append(" " + currentOutput + " AE/t"),
                55, 46, textColor, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
