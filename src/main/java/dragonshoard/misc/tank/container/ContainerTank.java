
package dragonshoard.misc.tank.container;

import dragonshoard.core.gui.ContainerBCTile;
import dragonshoard.core.gui.widget.WidgetFluidTank;
import dragonshoard.misc.tank.tile.TileTank;
import dragonshoard.misc.tank.menu.TankMenus;
import dragonshoard.misc.tank.debug.TankDebug;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidUtil;

public class ContainerTank extends ContainerBCTile<TileTank> {

    public final WidgetFluidTank widgetTank;

    public ContainerTank(Player player, TileTank tank) {
        super(player, tank);

        addFullPlayerInventory(8, 99);

        widgetTank = addWidget(
                new WidgetFluidTank(this, tank.tank, tank.smoothedTank)
        );
    }

    public ContainerTank(int containerId, Player player, TileTank tank) {
        super(TankMenus.TANK.get(), player, containerId, tank);

        addFullPlayerInventory(8, 99);

        widgetTank = addWidget(
                new WidgetFluidTank(this, tank.tank, tank.smoothedTank)
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);

        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack original = slot.getItem();
        ItemStack result = original.copy();

        if (player.level().isClientSide) {
            return ItemStack.EMPTY;
        }

        // The tank menu contains only the player's inventory.
        // Try to transfer one fluid container into the tank.
        ItemStack singleContainer = original.copy();
        singleContainer.setCount(1);

        TankDebug.log("GUI container transfer attempt at " + tile.getBlockPos()
                + ", item=" + singleContainer
                + ", tankBefore=" + tile.tank.getContentsString());

        FluidActionResult transfer = FluidUtil.tryEmptyContainer(
                singleContainer,
                tile.tank,
                Integer.MAX_VALUE,
                player,
                true
        );

        TankDebug.log("GUI container transfer result at " + tile.getBlockPos()
                + ", success=" + transfer.isSuccess()
                + ", tankAfter=" + tile.tank.getContentsString()
                + ", returnedItem=" + transfer.getResult());

        if (!transfer.isSuccess()) {
            return ItemStack.EMPTY;
        }

        ItemStack remainder = original.copy();
        remainder.shrink(1);

        ItemStack returnedContainer = transfer.getResult();

        if (!returnedContainer.isEmpty()) {
            if (remainder.isEmpty()) {
                slot.set(returnedContainer);
            } else if (ItemStack.isSameItemSameTags(
                    remainder,
                    returnedContainer
            ) && remainder.getCount() + returnedContainer.getCount()
                    <= remainder.getMaxStackSize()) {
                remainder.grow(returnedContainer.getCount());
                slot.set(remainder);
            } else if (!player.getInventory().add(returnedContainer)) {
                player.drop(returnedContainer, false);
                slot.set(remainder);
            } else {
                slot.set(remainder);
            }
        } else {
            slot.set(remainder);
        }

        slot.setChanged();
        tile.balanceTankFluids();
        broadcastChanges();

        return result;
    }
}
