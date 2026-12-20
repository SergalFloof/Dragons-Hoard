package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import dragonshoard.arboretum.core.gui.slots.SlotFilteredInventory;
import dragonshoard.arboretum.core.tiles.IFilterSlotDelegate;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;

public class ContainerNaturalistInventory
        extends ContainerTile<TileNaturalistChest>
        implements IGuiSelectable {

    private final int selectedPage;

    public ContainerNaturalistInventory(
            int containerId,
            Inventory playerInventory,
            Player player,
            TileNaturalistChest tile,
            int page
    ) {
        this(MenuRegistry.NATURALIST_CHEST.get(), containerId, playerInventory, player, tile, page);
    }

    public ContainerNaturalistInventory(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            Player player,
            TileNaturalistChest tile,
            int page
    ) {
        super(menuType, containerId, tile, playerInventory, 18, 120);
        this.selectedPage = page;
        addInventory(this, tile, page);
    }

    public int getSelectedPage() {
        return selectedPage;
    }

    public static <T extends Container & IFilterSlotDelegate> void addInventory(
            ContainerForestry container,
            T inventory,
            int selectedPage
    ) {
        for (int page = 0; page < 5; page++) {
            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    int slot = y + page * 25 + x * 5;

                    int slotX = page == selectedPage
                            ? 100 + y * 18
                            : -10000;
                    int slotY = page == selectedPage
                            ? 21 + x * 18
                            : -10000;

                    container.addForestrySlot(
                            new SlotFilteredInventory(
                                    inventory,
                                    slot,
                                    slotX,
                                    slotY
                            )
                    );
                }
            }
        }
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        tile.flipPage(player, (short) primary);
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        tile.decreaseNumPlayersUsing();
    }
}