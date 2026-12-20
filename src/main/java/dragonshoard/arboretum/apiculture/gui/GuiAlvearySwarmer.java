package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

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