package dragonshoard.arboretum.storage.inventory;

import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IPagedInventory;
import dragonshoard.arboretum.storage.items.ItemBackpackNaturalist;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemInventoryBackpackPaged
        extends ItemInventoryBackpack
        implements IPagedInventory {

    private final ItemBackpackNaturalist backpackNaturalist;

    public ItemInventoryBackpackPaged(
            Player player,
            int size,
            ItemStack itemStack,
            ItemBackpackNaturalist backpackNaturalist
    ) {
        super(player, size, itemStack);
        this.backpackNaturalist = backpackNaturalist;
    }

    @Override
    public void flipPage(Player player, short page) {
        GuiHandler.openGui(player, backpackNaturalist, page);
    }
}