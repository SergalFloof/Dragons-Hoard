
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiAlvearySieve extends GuiForestryTitled<ContainerAlvearySieve> {

    private final TileAlvearySieve tile;

    public GuiAlvearySieve(
            Inventory inventory,
            TileAlvearySieve tile,
            ContainerAlvearySieve container) {
        super(
                Constants.TEXTURE_PATH_GUI + "/sieve.png",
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
