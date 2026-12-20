package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.core.tiles.ITitled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class GuiForestryTitled<C extends AbstractContainerMenu> extends GuiForestry<C> {
    private final String unlocalizedTitle;

    protected GuiForestryTitled(
            String texture,
            C container,
            Inventory inventory,
            Component title,
            ITitled titled) {
        super(texture, container, inventory, title);
        this.unlocalizedTitle = titled.getUnlocalizedTitle();
    }


    protected boolean centeredTitle() {
        return true;
    }
}