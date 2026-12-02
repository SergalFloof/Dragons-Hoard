package dragonshoard.forestry.apiculture.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestryTitled;

public class GuiAlvearyStimulator
        extends GuiForestryTitled<ContainerAlvearyStimulator> {

    private final TileAlvearyStimulator tile;

    public GuiAlvearyStimulator(
            Inventory inventory,
            TileAlvearyStimulator tile,
            ContainerAlvearyStimulator container) {

        super(
                Constants.TEXTURE_PATH_GUI + "/guistimulator.png",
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