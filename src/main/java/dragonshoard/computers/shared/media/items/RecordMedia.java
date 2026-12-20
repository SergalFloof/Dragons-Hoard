package dragonshoard.computers.shared.media.items;

import dragonshoard.computers.ComputerCraftUtil;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.media.IMedia;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

// An implementation of IMedia for vanilla music discs.
public class RecordMedia implements IMedia
{
    public RecordMedia()
    {
    }

    @Override
    @Nullable
    public String getLabel(@Nonnull ItemStack stack)
    {
        return getAudioTitle(stack);
    }

    @Override
    public boolean setLabel(@Nonnull ItemStack stack, @Nullable String label)
    {
        return false;
    }

    @Override
    @Nullable
    public String getAudioTitle(@Nonnull ItemStack stack)
    {
        return ComputerCraftUtil.getRecordInfo(stack);
    }

    @Override
    @Nullable
    public SoundEvent getAudio(@Nonnull ItemStack stack)
    {
        if (stack.getItem() instanceof RecordItem recordItem)
        {
            return recordItem.getSound();
        }

        return null;
    }

    @Override
    @Nullable
    public IMount createDataMount(
        @Nonnull ItemStack stack,
        @Nonnull Level world)
    {
        return null;
    }
}