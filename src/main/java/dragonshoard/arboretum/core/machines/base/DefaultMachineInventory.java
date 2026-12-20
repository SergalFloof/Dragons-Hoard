package dragonshoard.arboretum.core.machines.base;

import dragonshoard.arboretum.core.machines.inventory.IInventoryMachine;
import dragonshoard.core.inventory.DefaultInventory;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class DefaultMachineInventory implements IInventoryMachine {

    private final DefaultInventory inventory;

    public DefaultMachineInventory() {
        this.inventory = new DefaultInventory();
    }

    @Override
    public Container getInventory() {
        return inventory;
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return false;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("");
    }
}