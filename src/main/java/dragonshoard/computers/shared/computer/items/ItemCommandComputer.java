package dragonshoard.computers.shared.computer.items;

import dragonshoard.computers.shared.computer.core.ComputerFamily;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;

public class ItemCommandComputer extends ItemComputerBase
{
    private static final String COMPUTER_ID_TAG = "computerID";

    public ItemCommandComputer(Block block)
    {
        super(block);
    }

    public ItemStack create(int id, String label, ComputerFamily family)
    {
        if (family != ComputerFamily.Command)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(this);

        if (id >= 0)
        {
            result.getOrCreateTag().putInt(COMPUTER_ID_TAG, id);
        }

        if (label != null)
        {
            result.setHoverName(net.minecraft.network.chat.Component.literal(label));
        }

        return result;
    }

    @Override
    public int getComputerID(@Nonnull ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(COMPUTER_ID_TAG))
        {
            return tag.getInt(COMPUTER_ID_TAG);
        }

        return -1;
    }

    @Override
    public ComputerFamily getFamily(int damage)
    {
        return ComputerFamily.Command;
    }
}