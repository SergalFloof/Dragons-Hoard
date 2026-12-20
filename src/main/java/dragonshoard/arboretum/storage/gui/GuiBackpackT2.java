package dragonshoard.arboretum.storage.gui;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiBackpackT2 extends GuiBackpack {

    public GuiBackpackT2(
            ContainerBackpack container,
            Inventory inventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/backpack_t2.png",
                container,
                inventory,
                title
        );

        this.imageWidth = 176;
        this.imageHeight = 192;
    }
}