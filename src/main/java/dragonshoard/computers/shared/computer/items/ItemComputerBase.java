package dragonshoard.computers.shared.computer.items;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.shared.computer.core.ComputerFamily;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.List;

public abstract class ItemComputerBase extends BlockItem implements IComputerItem, IMedia
{
    protected ItemComputerBase(Block block)
    {
        super(block, new Item.Properties());
    }

    public abstract ComputerFamily getFamily(int damage);

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag)
    {
        super.appendHoverText(stack, level, tooltip, flag);

        if (flag.isAdvanced())
        {
            int id = getComputerID(stack);

            if (id >= 0)
            {
                tooltip.add(Component.literal("(Computer ID: " + id + ")"));
            }
        }
    }

    // IComputerItem implementation

    @Override
    public abstract int getComputerID(@Nonnull ItemStack stack);

    @Override
    public String getLabel(@Nonnull ItemStack stack)
    {
        if (stack.hasCustomHoverName())
        {
            return stack.getHoverName().getString();
        }

        return null;
    }

    @Override
    public ComputerFamily getFamily(@Nonnull ItemStack stack)
    {
        return getFamily(stack.getDamageValue());
    }

    // IMedia implementation

    @Override
    public boolean setLabel(@Nonnull ItemStack stack, String label)
    {
        if (label != null)
        {
            stack.setHoverName(Component.literal(label));
        }
        else
        {
            stack.resetHoverName();
        }

        return true;
    }

    @Override
    public String getAudioTitle(@Nonnull ItemStack stack)
    {
        return null;
    }

    @Override
    public SoundEvent getAudio(@Nonnull ItemStack stack)
    {
        return null;
    }

    @Override
    public IMount createDataMount(@Nonnull ItemStack stack, @Nonnull Level level)
    {
        ComputerFamily family = getFamily(stack);

        if (family != ComputerFamily.Command)
        {
            int id = getComputerID(stack);

            if (id >= 0)
            {
                return DragonsComputers.createSaveDirMount(
                    level,
                    "computer/" + id,
                    DragonsComputers.computerSpaceLimit
                );
            }
        }

        return null;
    }
}