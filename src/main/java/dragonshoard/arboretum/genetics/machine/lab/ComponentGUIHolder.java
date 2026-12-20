
package dragonshoard.arboretum.genetics.machine.lab;


import dragonshoard.arboretum.api.core.gui.IGuiItem;
import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.component.IInteraction;
import dragonshoard.arboretum.core.machines.network.INetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.Container;

public class ComponentGUIHolder extends MachineComponent
        implements INetwork.TilePacketSync, IInteraction.RightClick {

    public ComponentGUIHolder(final IMachine machine) {
        super(machine);
    }

    public ItemStack getStack() {
        Container inventory =
                getMachine().getMachineUtil().getInventory();

        return inventory.getItem(0);
    }

    private void setStack(final ItemStack itemStack) {
        Container inventory =
                getMachine().getMachineUtil().getInventory();

        inventory.setItem(0, itemStack);
    }

    @Override
    public void onRightClick(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player,
            InteractionHand hand,
            Direction facing,
            float hitX,
            float hitY,
            float hitZ
    ) {
        ItemStack heldItem = player.getItemInHand(hand);
        ItemStack stack = this.getStack();

        if (stack.isEmpty()) {
            if (!heldItem.isEmpty()) {
                setStack(heldItem.split(1));
                level.sendBlockUpdated(
                        pos,
                        state,
                        state,
                        3
                );
            }
        } else {
            if (player.isShiftKeyDown()) {
                if (heldItem.isEmpty()) {
                    player.setItemInHand(hand, stack);
                    setStack(ItemStack.EMPTY);

                    level.sendBlockUpdated(
                            pos,
                            state,
                            state,
                            3
                    );
                }
            } else if (stack.getItem() instanceof IGuiItem labStandItem) {
                labStandItem.openGuiOnRightClick(
                        stack,
                        level,
                        player
                );
            }
        }
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        ItemStack stack = getStack();
        nbt.put("Item", stack.save(new CompoundTag()));
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        ItemStack stack = nbt.contains("Item", CompoundTag.TAG_COMPOUND)
                ? ItemStack.of(nbt.getCompound("Item"))
                : ItemStack.EMPTY;

        setStack(stack);
    }
}
