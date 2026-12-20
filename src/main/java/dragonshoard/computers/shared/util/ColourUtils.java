package dragonshoard.computers.shared.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.common.Tags;

import javax.annotation.Nonnull;

public final class ColourUtils
{
    private ColourUtils()
    {
    }

    public static int getStackColour(@Nonnull ItemStack stack)
    {
        // ComputerCraft printers use ink sacs as their standard black ink.
        if (stack.is(Items.INK_SAC)) return 0;

        if (stack.is(Tags.Items.DYES_BLACK)) return 0;
        if (stack.is(Tags.Items.DYES_RED)) return 1;
        if (stack.is(Tags.Items.DYES_GREEN)) return 2;
        if (stack.is(Tags.Items.DYES_BROWN)) return 3;
        if (stack.is(Tags.Items.DYES_BLUE)) return 4;
        if (stack.is(Tags.Items.DYES_PURPLE)) return 5;
        if (stack.is(Tags.Items.DYES_CYAN)) return 6;
        if (stack.is(Tags.Items.DYES_LIGHT_GRAY)) return 7;
        if (stack.is(Tags.Items.DYES_GRAY)) return 8;
        if (stack.is(Tags.Items.DYES_PINK)) return 9;
        if (stack.is(Tags.Items.DYES_LIME)) return 10;
        if (stack.is(Tags.Items.DYES_YELLOW)) return 11;
        if (stack.is(Tags.Items.DYES_LIGHT_BLUE)) return 12;
        if (stack.is(Tags.Items.DYES_MAGENTA)) return 13;
        if (stack.is(Tags.Items.DYES_ORANGE)) return 14;
        if (stack.is(Tags.Items.DYES_WHITE)) return 15;

        return -1;
    }

    public static int getHexColour(@Nonnull CompoundTag tag)
    {
        if (tag.contains("colourIndex", Tag.TAG_ANY_NUMERIC))
        {
            return Colour.values()[tag.getInt("colourIndex") & 0xF].getHex();
        }
        else if (tag.contains("colour", Tag.TAG_ANY_NUMERIC))
        {
            return tag.getInt("colour");
        }
        else if (tag.contains("color", Tag.TAG_ANY_NUMERIC))
        {
            return tag.getInt("color");
        }
        else
        {
            return -1;
        }
    }

    public static Colour getColour(@Nonnull CompoundTag tag)
    {
        if (tag.contains("colourIndex", Tag.TAG_ANY_NUMERIC))
        {
            return Colour.fromInt(tag.getInt("colourIndex") & 0xF);
        }

        return null;
    }
}