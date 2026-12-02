
package dragonshoard.forestry.apiculture.gui;

import java.text.NumberFormat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;
import dragonshoard.forestry.energy.EnergyManager;

public class GuiAlvearyStimulator
        extends GuiForestryTitled<ContainerAlvearyStimulator> {

    private static final int ENERGY_BAR_X = 75;
    private static final int ENERGY_BAR_Y = 29;
    private static final int ENERGY_BAR_WIDTH = 60;
    private static final int ENERGY_BAR_HEIGHT = 16;

    private final TileAlvearyStimulator tile;

    public GuiAlvearyStimulator(
            Inventory inventory,
            TileAlvearyStimulator tile,
            ContainerAlvearyStimulator container) {

        super(
                Constants.TEXTURE_PATH_GUI + "/guistimulator.png",
                container,
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        drawEnergyBar(graphics);
    }

    private void drawEnergyBar(GuiGraphics graphics) {
        EnergyManager energy = tile.getEnergyManager();

        int stored = energy.getEnergyStored();
        int capacity = energy.getMaxEnergyStored();

        float percentage = capacity <= 0
                ? 0.0F
                : Math.min(1.0F, (float) stored / capacity);

        int x = leftPos + ENERGY_BAR_X;
        int y = topPos + ENERGY_BAR_Y;

        // Bar background.
        graphics.fill(
                x,
                y,
                x + ENERGY_BAR_WIDTH,
                y + ENERGY_BAR_HEIGHT,
                0xFF555555
        );

        // Dark interior.
        graphics.fill(
                x + 1,
                y + 1,
                x + ENERGY_BAR_WIDTH - 1,
                y + ENERGY_BAR_HEIGHT - 1,
                0xFF181818
        );

        // Energy fill.
        int fillWidth = Math.round(
                (ENERGY_BAR_WIDTH - 2) * percentage
        );

        if (fillWidth > 0) {
            graphics.fill(
                    x + 1,
                    y + 1,
                    x + 1 + fillWidth,
                    y + ENERGY_BAR_HEIGHT - 1,
                    getEnergyColor(percentage)
            );
        }

        // Glass-like highlight and border.
        graphics.fill(
                x + 1,
                y + 1,
                x + ENERGY_BAR_WIDTH - 1,
                y + 2,
                0x55FFFFFF
        );

        graphics.fill(
                x + 1,
                y + ENERGY_BAR_HEIGHT - 2,
                x + ENERGY_BAR_WIDTH - 1,
                y + ENERGY_BAR_HEIGHT - 1,
                0x55000000
        );
    }

    private int getEnergyColor(float percentage) {
        int red;
        int green;

        if (percentage > 0.5F) {
            red = (int) ((1.0F - 2.0F * (percentage - 0.5F)) * 255.0F);
            green = 255;
        } else {
            red = 255;
            green = (int) (255.0F * (2.0F * percentage));
        }

        return 0xFF000000 | (red << 16) | (green << 8);
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.renderLabels(graphics, mouseX, mouseY);

        boolean hovering =
                mouseX >= ENERGY_BAR_X
                && mouseX < ENERGY_BAR_X + ENERGY_BAR_WIDTH
                && mouseY >= ENERGY_BAR_Y
                && mouseY < ENERGY_BAR_Y + ENERGY_BAR_HEIGHT;

        if (hovering
                && minecraft != null
                && minecraft.player != null
                && minecraft.player.containerMenu.getCarried().isEmpty()) {

            EnergyManager energy = tile.getEnergyManager();

            NumberFormat format = NumberFormat.getIntegerInstance();

            Component tooltip = Component.literal(
                    "Energy: "
                    + format.format(energy.getEnergyStored())
                    + " / "
                    + format.format(energy.getMaxEnergyStored())
                    + " RF"
            );

            graphics.renderTooltip(
                    font,
                    tooltip,
                    mouseX,
                    mouseY
            );
        }
    }
}
