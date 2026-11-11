
package dragonshoard.forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;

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
