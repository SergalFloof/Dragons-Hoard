
package dragonshoard.arboretum.energy.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiEnginePeat
        extends GuiEngine<ContainerEnginePeat, TileEnginePeat> {

    public GuiEnginePeat(
            int containerId,
            Inventory inventory,
            TileEnginePeat tile) {

        super(
                Constants.TEXTURE_PATH_GUI + "/peatengine.png",
                new ContainerEnginePeat(containerId, inventory, tile),
                tile,
                inventory,
                Component.empty()
        );
    }

    public GuiEnginePeat(
            ContainerEnginePeat menu,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/peatengine.png",
                menu,
                menu.getEngine(),
                inventory,
                title
        );
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        if (tile.isBurning()) {
            int progress = tile.getBurnTimeRemainingScaled(12);

            graphics.blit(
                    textureFile,
                    leftPos + 45,
                    topPos + 27 + 12 - progress,
                    176,
                    12 - progress,
                    14,
                    progress + 2
            );
        }
    }
}
