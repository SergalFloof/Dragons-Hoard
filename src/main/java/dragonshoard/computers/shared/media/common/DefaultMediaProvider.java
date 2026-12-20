package dragonshoard.computers.shared.media.common;

import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.api.media.IMediaProvider;
import dragonshoard.computers.shared.media.items.RecordMedia;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;

import javax.annotation.Nonnull;

public class DefaultMediaProvider implements IMediaProvider
{
    public DefaultMediaProvider()
    {
    }

    @Override
    public IMedia getMedia(@Nonnull ItemStack stack)
    {
        Item item = stack.getItem();

        if (item instanceof IMedia media)
        {
            return media;
        }
        else if (item instanceof RecordItem)
        {
            return new RecordMedia();
        }

        return null;
    }
}