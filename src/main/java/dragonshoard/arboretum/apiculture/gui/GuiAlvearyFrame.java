package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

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