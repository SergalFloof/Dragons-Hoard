
package dragonshoard.arboretum.core.gui;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.slots.SlotFilteredInventory;
import dragonshoard.arboretum.core.gui.slots.SlotForestry;
import dragonshoard.arboretum.core.gui.slots.SlotLocked;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.core.utils.SlotUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.ServerLifecycleHooks;

public abstract class ContainerForestry extends AbstractContainerMenu {
    public static final int PLAYER_HOTBAR_OFFSET = 27;
    public static final int PLAYER_INV_SLOTS = PLAYER_HOTBAR_OFFSET + 9;

    private int transferCount;

    protected ContainerForestry(@Nullable MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    protected final void addPlayerInventory(
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        addPlayerInventory(playerInventory, xInv, yInv, yInv + 58);
    }

    /**
     * Adds the player inventory with an independently positioned hotbar.
     */
    protected final void addPlayerInventory(
            Inventory playerInventory,
            int xInv,
            int yInv,
            int yHotbar
    ) {
        // Main inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(
                        playerInventory,
                        column + row * 9 + 9,
                        xInv + column * 18,
                        yInv + row * 18
                );
            }
        }

        // Hotbar
        for (int column = 0; column < 9; column++) {
            addHotbarSlot(
                    playerInventory,
                    column,
                    xInv + column * 18,
                    yHotbar
            );
        }
    }

    protected void addHotbarSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        addSlot(new Slot(playerInventory, slot, x, y));
    }

    protected void addSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        addSlot(new Slot(playerInventory, slot, x, y));
    }

    /**
     * Public access to the protected AbstractContainerMenu slot-registration
     * method for Forestry helper classes.
     */
    public final Slot addForestrySlot(Slot slot) {
        return addSlot(slot);
    }

    /**
     * Finds a menu slot belonging to the specified inventory and inventory
     * index. Returns null when that inventory slot is not part of this menu.
     */
    @Nullable
    public final Slot findMenuSlot(Container inventory, int inventoryIndex) {
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = getSlot(i);

            if (slot.container == inventory
                    && slot.getSlotIndex() == inventoryIndex) {
                return slot;
            }
        }

        return null;
    }
    
    public final int getForestrySlotCount() {
        return slots.size();
    }

    public Slot getForestrySlot(int slot) {
        return getSlot(PLAYER_INV_SLOTS + slot);
    }

    @Override
    public void clicked(
            int slotId,
            int button,
            ClickType clickType,
            Player player
    ) {
        if (!canAccess(player)) {
            return;
        }

        if (clickType == ClickType.SWAP && button >= 0 && button < 9) {
            int hotbarSlotIndex = PLAYER_HOTBAR_OFFSET + button;

            if (hotbarSlotIndex < slots.size()
                    && getSlot(hotbarSlotIndex) instanceof SlotLocked) {
                return;
            }
        }

        if (slotId >= 0 && slotId < slots.size()) {
            Slot slot = getSlot(slotId);

            if (slot instanceof SlotForestry slotForestry
                    && slotForestry.isPhantom()) {
                SlotUtil.slotClickPhantom(
                        slotForestry,
                        button,
                        clickType,
                        player
                );
                return;
            }
        }

        transferCount = 0;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public final ItemStack quickMoveStack(Player player, int slotIndex) {
        if (!canAccess(player)
                || slotIndex < 0
                || slotIndex >= slots.size()) {
            return ItemStack.EMPTY;
        }

        if (transferCount >= 64) {
            return ItemStack.EMPTY;
        }

        transferCount++;
        return SlotUtil.transferStackInSlot(slots, player, slotIndex);
    }

    protected abstract boolean canAccess(Player player);

    protected final void sendPacketToListeners(IForestryPacketClient packet) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

        if (server == null) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.containerMenu == this) {
                NetworkUtil.sendToPlayer(packet, player);
            }
        }
    }
    
    @Override
    public boolean stillValid(Player player) {
        return canAccess(player);
    }


    /**
     * Replaces the legacy Inventory Tweaks callback.
     * Retained as a helper for integrations that need to categorize menu slots.
     */
    public List<Slot> getForestryChestSlots() {
        return slots.stream()
                .filter(slot -> !(slot instanceof SlotForestry)
                        || slot instanceof SlotFilteredInventory)
                .toList();
    }
    
    
}
