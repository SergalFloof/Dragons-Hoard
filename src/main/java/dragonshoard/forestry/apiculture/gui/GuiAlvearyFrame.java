package dragonshoard.forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;

public class GuiAlvearyFrame extends GuiForestryTitled<ContainerAlvearyFrame> {

    private final TileAlvearyFrame tile;

    public GuiAlvearyFrame(
            Inventory inventory,
            TileAlvearyFrame tile,
            ContainerAlvearyFrame container) {

        super(
                Constants.TEXTURE_PATH_GUI + "/guiframe.png",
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