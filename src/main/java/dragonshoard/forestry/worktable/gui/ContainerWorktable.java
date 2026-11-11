package dragonshoard.forestry.worktable.gui;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.gui.IContainerCrafting;
import dragonshoard.forestry.core.gui.IGuiSelectable;
import dragonshoard.forestry.core.gui.slots.SlotCraftMatrix;
import dragonshoard.forestry.core.gui.slots.SlotCrafter;
import dragonshoard.forestry.core.inventory.InventoryGhostCrafting;
import dragonshoard.forestry.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.forestry.worktable.inventory.InventoryWorktable;
import dragonshoard.forestry.worktable.network.packets.PacketWorktableMemoryUpdate;
import dragonshoard.forestry.worktable.network.packets.PacketWorktableRecipeUpdate;
import dragonshoard.forestry.worktable.recipes.MemorizedRecipe;
import dragonshoard.forestry.worktable.recipes.RecipeMemory;
import dragonshoard.forestry.worktable.tiles.TileWorktable;

public class ContainerWorktable extends ContainerTile<TileWorktable>
        implements IContainerCrafting, IGuiSelectable {

    private final InventoryCraftingForestry craftMatrix =
            new InventoryCraftingForestry(this);

    private long lastMemoryUpdate;
    private boolean craftMatrixChanged;

    public ContainerWorktable(
            @Nullable MenuType<?> menuType,
            int containerId,
            Player player,
            TileWorktable tile
    ) {
        super(menuType, containerId, tile, player.getInventory(), 8, 136);

        Container craftingDisplay = tile.getCraftingDisplay();
        Container internalInventory = tile.getInternalInventory();

        // Worktable storage inventory
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 9; column++) {
                int slot = InventoryWorktable.SLOT_INVENTORY_1
                        + column + row * 9;

                addSlot(new Slot(
                        internalInventory,
                        slot,
                        8 + column * 18,
                        90 + row * 18
                ));
            }
        }

        // Crafting matrix display
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int slot = column + row * 3;

                addSlot(new SlotCraftMatrix(
                        this,
                        craftingDisplay,
                        slot,
                        11 + column * 18,
                        20 + row * 18
                ));
            }
        }

        // Crafting result
        addSlot(new SlotCrafter(
                player,
                craftMatrix,
                tile.getCraftingDisplayInventory(),
                tile,
                InventoryGhostCrafting.SLOT_CRAFTING_RESULT,
                77,
                38
        ));

        // Initialize the local crafting matrix from the tile display.
        for (int slot = 0; slot < craftMatrix.getContainerSize(); slot++) {
            onCraftMatrixChanged(craftingDisplay, slot);
        }
    }

    @Override
    public void broadcastChanges() {
        if (craftMatrixChanged) {
            craftMatrixChanged = false;

            tile.setCurrentRecipe(craftMatrix);
            sendPacketToListeners(new PacketWorktableRecipeUpdate(tile));
        }

        super.broadcastChanges();

        long memoryUpdate = tile.getMemory().getLastUpdate();

        if (lastMemoryUpdate != memoryUpdate) {
            lastMemoryUpdate = memoryUpdate;
            sendPacketToListeners(new PacketWorktableMemoryUpdate(tile));
        }
    }

    /**
     * Refreshes the local crafting matrix from the tile's displayed recipe.
     */
    public void updateCraftMatrix() {
        Container craftingDisplay = tile.getCraftingDisplay();

        for (int slot = 0; slot < craftingDisplay.getContainerSize(); slot++) {
            onCraftMatrixChanged(craftingDisplay, slot);
        }
    }

    /**
     * Called when a displayed crafting slot changes.
     */
    @Override
    public void onCraftMatrixChanged(Container inventory, int slot) {
        if (slot < 0 || slot >= craftMatrix.getContainerSize()) {
            return;
        }

        ItemStack stack = inventory.getItem(slot);
        ItemStack currentStack = craftMatrix.getItem(slot);

        if (!ItemStackUtil.isIdenticalItem(stack, currentStack)) {
            craftMatrix.setItem(slot, stack.copy());
        }
    }

    /**
     * Detects changes to the local crafting matrix.
     */
    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);

        if (inventory == craftMatrix) {
            craftMatrixChanged = true;
        }
    }

    public static void clearRecipe() {
        sendRecipeClick(-1, 0);
    }

    public static void sendRecipeClick(int mouseButton, int recipeIndex) {
        NetworkUtil.sendToServer(
                new PacketGuiSelectRequest(mouseButton, recipeIndex)
        );
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        switch (primary) {
            case -1 -> {
                // Clear the displayed recipe.
                tile.clearCraftMatrix();
                updateCraftMatrix();
                sendPacketToListeners(
                        new PacketWorktableRecipeUpdate(tile)
                );
            }

            case 0 -> {
                // Select a memorized recipe.
                tile.chooseRecipeMemory(secondary);
                updateCraftMatrix();
                sendPacketToListeners(
                        new PacketWorktableRecipeUpdate(tile)
                );
            }

            case 1 -> {
                // Toggle the lock on a memorized recipe.
                RecipeMemory memory = tile.getMemory();

                if (secondary >= 0) {
                    memory.toggleLock(
                            player.level().getGameTime(),
                            secondary
                    );
                }
            }

            case 100 -> {
                // Previous recipe conflict.
                tile.choosePreviousConflictRecipe();
                sendPacketToListeners(
                        new PacketWorktableRecipeUpdate(tile)
                );
            }

            case 101 -> {
                // Next recipe conflict.
                tile.chooseNextConflictRecipe();
                sendPacketToListeners(
                        new PacketWorktableRecipeUpdate(tile)
                );
            }

            default -> {
                // Ignore unknown selection requests.
            }
        }
    }

    public void sendWorktableRecipeRequest(MemorizedRecipe recipe) {
        // Recipe request packet migration is still required.
    }
}