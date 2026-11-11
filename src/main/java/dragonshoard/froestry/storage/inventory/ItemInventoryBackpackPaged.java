package forestry.storage.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import forestry.core.gui.GuiHandler;
import forestry.core.gui.IPagedInventory;
import forestry.storage.items.ItemBackpackNaturalist;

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