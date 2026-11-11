package forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import forestry.apiculture.multiblock.TileAlvearyHygroregulator;
import forestry.core.config.Constants;
import forestry.core.gui.GuiForestryTitled;
import forestry.core.gui.widgets.TankWidget;

public class GuiAlvearyHygroregulator
        extends GuiForestryTitled<ContainerAlvearyHygroregulator> {

    private final TileAlvearyHygroregulator tile;

    public GuiAlvearyHygroregulator(
            ContainerAlvearyHygroregulator menu,
            Inventory inventory,
            Component title,
            TileAlvearyHygroregulator tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/hygroregulator.png",
                menu,
                inventory,
                title,
                tile
        );

        this.tile = tile;

        widgetManager.add(new TankWidget(widgetManager, 104, 17, 0));
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
    }
}