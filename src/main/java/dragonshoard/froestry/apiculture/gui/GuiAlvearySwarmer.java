package forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import forestry.apiculture.multiblock.TileAlvearySwarmer;
import forestry.core.config.Constants;
import forestry.core.gui.GuiForestryTitled;

public class GuiAlvearySwarmer
        extends GuiForestryTitled<ContainerAlvearySwarmer> {

    private final TileAlvearySwarmer tile;

    public GuiAlvearySwarmer(
            ContainerAlvearySwarmer menu,
            Inventory inventory,
            Component title,
            TileAlvearySwarmer tile
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/swarmer.png",
                menu,
                inventory,
                title,
                tile
        );

        this.tile = tile;
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
    }
}