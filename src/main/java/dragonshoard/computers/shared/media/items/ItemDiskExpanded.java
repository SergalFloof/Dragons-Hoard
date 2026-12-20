package dragonshoard.computers.shared.media.items;

import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.util.Colour;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class ItemDiskExpanded extends ItemDiskLegacy
{
    public ItemDiskExpanded()
    {
        super();
    }

    @Nonnull
    public static ItemStack createFromIDAndColour(int id, String label, int colour)
    {
        ItemStack stack = new ItemStack(ItemRegistration.DISK_EXPANDED.get());

        CompoundTag nbt = stack.getOrCreateTag();
        nbt.putInt("color", colour);

        ItemRegistration.DISK_EXPANDED.get().setDiskID(stack, id);
        ItemRegistration.DISK_EXPANDED.get().setLabel(stack, label);

        return stack;
    }

    @Override
    public int getDiskID(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("diskID"))
        {
            return nbt.getInt("diskID");
        }

        return -1;
    }

    @Override
    protected void setDiskID(@Nonnull ItemStack stack, int id)
    {
        if (id >= 0)
        {
            stack.getOrCreateTag().putInt("diskID", id);
        }
    }

    @Override
    public int getColour(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("color"))
        {
            return nbt.getInt("color");
        }

        int damage = Math.max(0, Math.min(15, stack.getDamageValue()));
        return Colour.values()[damage].getHex();
    }
}