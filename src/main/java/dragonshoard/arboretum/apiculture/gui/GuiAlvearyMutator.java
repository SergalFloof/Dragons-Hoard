package dragonshoard.arboretum.apiculture.gui;

import java.text.NumberFormat;

import dragonshoard.arboretum.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiAlvearyMutator
        extends GuiForestryTitled<ContainerAlvearyMutator> {

    private final TileAlvearyMutator tile;

    public GuiAlvearyMutator(
            Inventory inventory,
            TileAlvearyMutator tile,
            ContainerAlvearyMutator container) {

        super(
                Constants.TEXTURE_PATH_GUI + "/guimutator.png",
                container,
                inventory,
                Component.empty(),
                tile
        );

        this.tile = tile;
        this.imageHeight = 176;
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

        var mutagens = AlvearyMutationHandler.getMutagens();
        int width = mutagens.size() * 18;
        int x = (imageWidth - width) / 2;

        for (var mutagen : mutagens) {
            graphics.renderItem(mutagen.getKey(), leftPos + x, topPos + 66);
            x += 18;
        }
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.renderLabels(graphics, mouseX, mouseY);

        Component mutagensLabel = Component.translatable(
                "dragonshoard.arboretum.gui.alveary.mutagens"
        );
        graphics.drawString(
                font,
                mutagensLabel,
                (imageWidth - font.width(mutagensLabel)) / 2,
                52,
                0x555555,
                false
        );

        var mutagens = AlvearyMutationHandler.getMutagens();
        int width = mutagens.size() * 18;
        int x = (imageWidth - width) / 2;

        NumberFormat numberFormat = NumberFormat.getNumberInstance();

        for (var mutagen : mutagens) {
            if (mouseX >= x && mouseX < x + 16
                    && mouseY >= 66 && mouseY < 82) {

                graphics.renderTooltip(
                        font,
                        Component.translatable(
                                "dragonshoard.arboretum.gui.alveary.multiplier",
                                numberFormat.format(mutagen.getValue()) + "x"
                        ),
                        mouseX + leftPos,
                        mouseY + topPos
                );

                break;
            }

            x += 18;
        }
    }
}
