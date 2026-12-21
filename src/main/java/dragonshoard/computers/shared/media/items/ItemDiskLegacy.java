package dragonshoard.computers.shared.media.items;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.ComputerCraftAPI;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.shared.common.IColouredItem;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.util.Colour;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemDiskLegacy extends Item implements IMedia, IColouredItem
{
    public ItemDiskLegacy()
    {
        super(new Item.Properties()
            .stacksTo(1)
            .durability(Integer.MAX_VALUE));
    }

    @Nonnull
    public static ItemStack createFromIDAndColour(int id, String label, int colour)
    {
        if (colour != Colour.Blue.getHex())
        {
            return ItemDiskExpanded.createFromIDAndColour(id, label, colour);
        }

        ItemStack stack = new ItemStack(ItemRegistration.DISK.get());
        ItemRegistration.DISK.get().setDiskID(stack, id);
        ItemRegistration.DISK.get().setLabel(stack, label);
        return stack;
    }

    public int getDiskID(@Nonnull ItemStack stack)
    {
        int damage = stack.getDamageValue();

        if (damage > 0)
        {
            return damage;
        }

        return -1;
    }

    protected void setDiskID(@Nonnull ItemStack stack, int id)
    {
        stack.setDamageValue(id > 0 ? id : 0);
    }

    @Override
    public boolean isBarVisible(@Nonnull ItemStack stack)
    {
        return false;
    }

    @Override
    public void appendHoverText(
        @Nonnull ItemStack stack,
        @Nullable Level level,
        @Nonnull List<Component> tooltip,
        @Nonnull TooltipFlag flag)
    {
        if (flag.isAdvanced())
        {
            int id = getDiskID(stack);

            if (id >= 0)
            {
                tooltip.add(Component.literal("(Disk ID: " + id + ")")
                    .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    // IMedia implementation

    @Override
    @Nullable
    public String getLabel(@Nonnull ItemStack stack)
    {
        if (stack.hasCustomHoverName())
        {
            return stack.getHoverName().getString();
        }

        return null;
    }

    @Override
    public boolean setLabel(@Nonnull ItemStack stack, @Nullable String label)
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
    @Nullable
    public String getAudioTitle(@Nonnull ItemStack stack)
    {
        return null;
    }

    @Override
    @Nullable
    public SoundEvent getAudio(@Nonnull ItemStack stack)
    {
        return null;
    }

    @Override
    @Nullable
    public IMount createDataMount(@Nonnull ItemStack stack, @Nonnull Level world)
    {
        int diskID = getDiskID(stack);

        if (diskID < 0)
        {
            diskID = DragonsComputers.createUniqueNumberedSaveDir(world, "computer/disk");
            setDiskID(stack, diskID);
        }

        return ComputerCraftAPI.createSaveDirMount(
            world,
            "computer/disk/" + diskID,
            DragonsComputers.floppySpaceLimit
        );
    }

    @Override
    public int getColour(@Nonnull ItemStack stack)
    {
        return Colour.Blue.getHex();
    }

    @Override
    @Nonnull
    public ItemStack setColour(@Nonnull ItemStack stack, int colour)
    {
        return ItemDiskExpanded.createFromIDAndColour(
            getDiskID(stack),
            getLabel(stack),
            colour
        );
    }
}