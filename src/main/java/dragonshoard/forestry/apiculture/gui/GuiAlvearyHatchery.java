package dragonshoard.forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;

public class GuiAlvearyHatchery
        extends GuiForestryTitled<ContainerAlvearyHatchery> {

    private final TileAlvearyHatchery tile;

    public GuiAlvearyHatchery(
            Inventory inventory,
            TileAlvearyHatchery tile,
            ContainerAlvearyHatchery container) {

        super(
                Constants.TEXTURE_PATH_GUI + "/guihatchery.png",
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
}