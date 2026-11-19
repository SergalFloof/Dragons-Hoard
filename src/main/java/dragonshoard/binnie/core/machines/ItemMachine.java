package dragonshoard.binnie.core.machines;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.client.gui.screens.Screen;

import javax.annotation.Nullable;

import dragonshoard.binnie.core.util.I18N;

import java.util.List;

public class ItemMachine extends BlockItem {

    private static final String MACHINE_TYPE_TAG = "machine_type";

    private final IBlockMachine associatedBlock;

    public ItemMachine(Block block) {
        super(block, new Item.Properties());
        this.associatedBlock = (IBlockMachine) block;
    }

    private int getMachineType(ItemStack stack) {
        if (!stack.hasTag()) {
            return 0;
        }

        return stack.getTag().getInt(MACHINE_TYPE_TAG);
    }

    public static void setMachineType(ItemStack stack, int machineType) {
        stack.getOrCreateTag().putInt(MACHINE_TYPE_TAG, machineType);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(
                this.associatedBlock.getMachineName(getMachineType(stack))
        );
    }

    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);

        if (state != null && state.hasProperty(BlockMachine.MACHINE_TYPE)) {
            int machineType = getMachineType(context.getItemInHand());

            if (BlockMachine.MACHINE_TYPE.getPossibleValues().contains(machineType)) {
                state = state.setValue(BlockMachine.MACHINE_TYPE, machineType);
            }
        }

        return state;
    }
    
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (Screen.hasShiftDown()) {
            int metadata = stack.getOrCreateTag().getInt("MachineType");

            tooltip.add(Component.literal(
                    associatedBlock instanceof BlockMachine machineBlock
                            ? machineBlock.getMachineInformation(metadata)
                            : ""
            ));
        } else {
            tooltip.add(Component.literal(
                    net.minecraft.ChatFormatting.ITALIC
                            + "<"
                            + I18N.localise("for.gui.tooltip.tmi")
                            + ">"
            ));
        }
    }
}