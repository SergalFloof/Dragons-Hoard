
package dragonshoard.arboretum.energy.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiEngineBiogas
        extends GuiEngine<ContainerEngineBiogas, TileEngineBiogas> {

    public GuiEngineBiogas(
            int containerId,
            Inventory inventory,
            TileEngineBiogas tile) {

        super(
                Constants.TEXTURE_PATH_GUI + "/bioengine.png",
                new ContainerEngineBiogas(containerId, inventory, tile),
                tile,
                inventory,
                Component.empty()
        );

        widgetManager.add(new TankWidget(widgetManager, 89, 19, 0));
        widgetManager.add(new TankWidget(widgetManager, 107, 19, 1));
        widgetManager.add(new BiogasSlot(widgetManager, 30, 47, 2));
    }

    public GuiEngineBiogas(
            ContainerEngineBiogas menu,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/bioengine.png",
                menu,
                menu.getEngine(),
                inventory,
                title
        );
        widgetManager.add(new TankWidget(widgetManager, 89, 19, 0));
        widgetManager.add(new TankWidget(widgetManager, 107, 19, 1));
        widgetManager.add(new BiogasSlot(widgetManager, 30, 47, 2));
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        int temperature = Math.min(
                tile.getOperatingTemperatureScaled(16),
                16
        );

        if (temperature > 0) {
            graphics.blit(
                    textureFile,
                    leftPos + 53,
                    topPos + 47 + 16 - temperature,
                    176,
                    60 + 16 - temperature,
                    4,
                    temperature
            );
        }
    }
}
