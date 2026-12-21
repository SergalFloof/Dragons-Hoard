package dragonshoard.computers.shared.media.items;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.core.filesystem.SubMount;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.util.Colour;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;

public class ItemTreasureDisk extends Item implements IMedia
{
    public ItemTreasureDisk()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(
        @Nonnull ItemStack stack,
        @Nullable Level level,
        @Nonnull List<Component> tooltip,
        @Nonnull TooltipFlag flag)
    {
        String label = getTitle(stack);

        if (label != null && !label.isEmpty())
        {
            tooltip.add(Component.literal(label));
        }
    }

    // IMedia implementation

    @Override
    @Nullable
    public String getLabel(@Nonnull ItemStack stack)
    {
        return getTitle(stack);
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
    public IMount createDataMount(
        @Nonnull ItemStack stack,
        @Nonnull Level world)
    {
        IMount rootTreasure = getTreasureMount();
        String subPath = getSubPath(stack);

        try
        {
            if (rootTreasure.exists(subPath))
            {
                return new SubMount(rootTreasure, subPath);
            }
            else if (rootTreasure.exists("deprecated/" + subPath))
            {
                return new SubMount(rootTreasure, "deprecated/" + subPath);
            }
            else
            {
                return null;
            }
        }
        catch (IOException e)
        {
            return null;
        }
    }

    @Nonnull
    public static ItemStack create(String subPath, int colourIndex)
    {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("subPath", subPath);

        int slash = subPath.indexOf("/");

        if (slash >= 0)
        {
            String author = subPath.substring(0, slash);
            String title = subPath.substring(slash + 1);

            nbt.putString("title", "\"" + title + "\" by " + author);
        }
        else
        {
            nbt.putString("title", "untitled");
        }

        int safeColourIndex = Math.max(
            0,
            Math.min(Colour.values().length - 1, colourIndex)
        );

        nbt.putInt("colour", Colour.values()[safeColourIndex].getHex());

        ItemStack result = new ItemStack(ItemRegistration.TREASURE_DISK.get());
        result.setTag(nbt);

        return result;
    }

    @Nonnull
    private static IMount getTreasureMount()
    {
        return DragonsComputers.createResourceMount(
            DragonsComputers.class,
            "dragons_computers",
            "lua/treasure"
        );
    }

    // Private data accessors

    @Nonnull
    public String getTitle(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("title"))
        {
            return nbt.getString("title");
        }

        return "'alongtimeago' by dan200";
    }

    @Nonnull
    public String getSubPath(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("subPath"))
        {
            return nbt.getString("subPath");
        }

        return "dan200/alongtimeago";
    }

    public int getColour(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("colour"))
        {
            return nbt.getInt("colour");
        }

        return Colour.Blue.getHex();
    }
}