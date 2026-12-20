package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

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