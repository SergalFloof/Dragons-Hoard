package dragonshoard.arboretum.core.gui.slots;

import java.util.List;

import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.arboretum.worktable.tiles.ICrafterWorktable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import net.minecraftforge.common.ForgeHooks;

public class SlotCrafter extends Slot {
    /**
     * The craft matrix inventory linked to this result slot.
     */
    private final InventoryCraftingForestry craftMatrix;

    private final ICrafterWorktable crafter;

    /**
     * The player using the GUI containing this slot.
     */
    private final Player player;

    /**
     * Number of items crafted so far.
     */
    private int amountCrafted;

    public SlotCrafter(
            Player player,
            InventoryCraftingForestry craftMatrix,
            net.minecraft.world.Container craftingDisplay,
            ICrafterWorktable crafter,
            int slot,
            int xPos,
            int yPos
    ) {
        super(craftingDisplay, slot, xPos, yPos);
        this.craftMatrix = craftMatrix;
        this.crafter = crafter;
        this.player = player;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        this.amountCrafted += amount;
        this.checkTakeAchievements(stack);
    }

    @Override
    protected void onSwapCraft(int amount) {
        this.amountCrafted += amount;
    }

    /**
     * Handles crafting statistics, Forge crafting events, and recipe unlocking.
     */
    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        if (this.amountCrafted > 0) {
            stack.onCraftedBy(this.player.level(), this.player, this.amountCrafted);
            
            //Needs to be fixed. Find new hook
            if (this.player instanceof ServerPlayer serverPlayer) {
                //ForgeHooks.firePlayerCraftingEvent(serverPlayer, stack, this.craftMatrix);
            }
        }

        this.amountCrafted = 0;

        Recipe<?> recipe = this.crafter.getRecipeUsed();
        if (recipe != null && !recipe.isSpecial() && this.player instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardRecipes(List.of(recipe));
        }
    }

    @Override
    public ItemStack remove(int amount) {
        return hasItem() ? getItem() : ItemStack.EMPTY;
    }

    @Override
    public boolean mayPickup(Player player) {
        return this.crafter.canTakeStack(getSlotIndex());
    }

    @Override
    public ItemStack getItem() {
        return this.crafter.getResult(this.craftMatrix, this.player.level());
    }

    @Override
    public boolean hasItem() {
        return !getItem().isEmpty() && this.crafter.canTakeStack(getSlotIndex());
    }

    @Override
    public void onTake(Player player, ItemStack itemStack) {
        if (this.crafter.onCraftingStart(player)) {
            this.checkTakeAchievements(itemStack);
            this.crafter.onCraftingComplete(player);
        }

    }
}