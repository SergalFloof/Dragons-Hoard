package dragonshoard.arboretum.core.machines.inventory;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

public interface IInventoryMachine extends Container, WorldlyContainer {

    Container getInventory();

    @Override
    default int getContainerSize() {
        return getInventory().getContainerSize();
    }

    @Override
    default ItemStack getItem(int index) {
        return getInventory().getItem(index);
    }

    @Override
    default ItemStack removeItem(int index, int amount) {
        return getInventory().removeItem(index, amount);
    }

    @Override
    default ItemStack removeItemNoUpdate(int index) {
        return getInventory().removeItemNoUpdate(index);
    }

    @Override
    default void setItem(int index, ItemStack stack) {
        getInventory().setItem(index, stack);
    }

    @Override
    default boolean isEmpty() {
        return getInventory().isEmpty();
    }

    @Override
    default int getMaxStackSize() {
        return getInventory().getMaxStackSize();
    }

    @Override
    default void startOpen(net.minecraft.world.entity.player.Player player) {
        getInventory().startOpen(player);
    }

    @Override
    default void stopOpen(net.minecraft.world.entity.player.Player player) {
        getInventory().stopOpen(player);
    }

    @Override
    default boolean canPlaceItem(int slot, ItemStack stack) {
        return getInventory().canPlaceItem(slot, stack);
    }

    @Override
    default void clearContent() {
        getInventory().clearContent();
    }

    @Override
    default int[] getSlotsForFace(Direction side) {
        return new int[0];
    }

    @Override
    default boolean canPlaceItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return false;
    }

    @Override
    default boolean canTakeItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return false;
    }

    default Component getDisplayName() {
        return Component.empty();
    }
}