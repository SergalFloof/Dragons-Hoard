package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.inventory.ItemInventoryAlyzer;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlyzer extends ContainerItemInventory<ItemInventoryAlyzer> {

    public ContainerAlyzer(ItemInventoryAlyzer inventory, Player player) {
        this(MenuRegistry.PORTABLE_ANALYZER.get(), 0, inventory, player);
    }

    public ContainerAlyzer(
            MenuType<?> menuType,
            int containerId,
            ItemInventoryAlyzer inventory,
            Player player
    ) {
        super(menuType, containerId, inventory, player.getInventory(), 43, 156);

        final int xPosLeftSlots = 223;

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ENERGY,
                xPosLeftSlots, 8
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_SPECIMEN,
                xPosLeftSlots, 26
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ANALYZE_1,
                xPosLeftSlots, 57
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ANALYZE_2,
                xPosLeftSlots, 75
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ANALYZE_3,
                xPosLeftSlots, 93
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ANALYZE_4,
                xPosLeftSlots, 111
        ));

        addSlot(new SlotFiltered(
                inventory, ItemInventoryAlyzer.SLOT_ANALYZE_5,
                xPosLeftSlots, 129
        ));
    }

    @Override
    public boolean stillValid(Player player) {
        return getItemInventory().stillValid(player);
    }
}
