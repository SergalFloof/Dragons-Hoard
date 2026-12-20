package dragonshoard.arboretum.storage.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.ContainerItemInventory;
import dragonshoard.arboretum.core.gui.ContainerNaturalistInventory;
import dragonshoard.arboretum.core.gui.IGuiSelectable;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.arboretum.storage.inventory.ItemInventoryBackpackPaged;
import dragonshoard.arboretum.storage.items.ItemBackpackNaturalist;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ContainerNaturalistBackpack
        extends ContainerItemInventory<ItemInventoryBackpackPaged>
        implements IGuiSelectable {

    public ContainerNaturalistBackpack(
            int containerId,
            Inventory playerInventory,
            ItemInventoryBackpackPaged inventory,
            int selectedPage
    ) {
        super(
                MenuRegistry.NATURALIST_BACKPACK.get(),
                containerId,
                inventory,
                playerInventory,
                18,
                120
        );

        ContainerNaturalistInventory.addInventory(
                this,
                inventory,
                selectedPage
        );
    }

    // Client-side constructor used by IForgeMenuType.
    public ContainerNaturalistBackpack(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(
                containerId,
                playerInventory,
                readClientData(playerInventory, data)
        );
    }

    private ContainerNaturalistBackpack(
            int containerId,
            Inventory playerInventory,
            ClientData data
    ) {
        this(
                containerId,
                playerInventory,
                data.inventory(),
                data.page()
        );
    }

    private static ClientData readClientData(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        InteractionHand hand = data.readEnum(InteractionHand.class);
        int page = data.readVarInt();

        Player player = playerInventory.player;
        ItemStack stack = player.getItemInHand(hand);

        if (!(stack.getItem() instanceof ItemBackpackNaturalist backpack)) {
            throw new IllegalStateException(
                    "Naturalist backpack menu opened without a naturalist backpack."
            );
        }

        ItemInventoryBackpackPaged inventory =
                new ItemInventoryBackpackPaged(
                        player,
                        Constants.SLOTS_BACKPACK_APIARIST,
                        stack,
                        backpack
                );

        return new ClientData(inventory, page);
    }

    private record ClientData(
            ItemInventoryBackpackPaged inventory,
            int page
    ) {
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        inventory.flipPage(player, (short) primary);
    }
}