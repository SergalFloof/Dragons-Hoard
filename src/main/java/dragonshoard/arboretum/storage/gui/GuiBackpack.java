package dragonshoard.arboretum.storage.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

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