package dragonshoard.forestry.storage.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestry;

public class GuiBackpack extends GuiForestry<ContainerBackpack> {

    public GuiBackpack(
            ContainerBackpack container,
            Inventory inventory,
            Component title
    ) {
        this(
                Constants.TEXTURE_PATH_GUI + "/backpack.png",
                container,
                inventory,
                title
        );
    }

    protected GuiBackpack(
            String texture,
            ContainerBackpack container,
            Inventory inventory,
            Component title
    ) {
        super(texture, container, inventory, title);
    }

    @Override
    protected void addLedgers() {
    }
}