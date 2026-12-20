package dragonshoard.computers;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

/**
 * General utility methods shared across ComputerCraft.
 *
 * This class provides a central location for utility calls which
 * delegate to the active client or server proxy.
 */
public final class ComputerCraftUtil
{
    private ComputerCraftUtil()
    {
    }

    /**
     * Gets the current ComputerCraft version.
     */
    public static String getVersion()
    {
        return "${version}";
    }

    /**
     * Checks whether the current environment is the client.
     */
    public static boolean isClient()
    {
        return ComputerCraft.proxy.isClient();
    }

    /**
     * Gets whether the global terminal cursor should blink.
     */
    public static boolean getGlobalCursorBlink()
    {
        return ComputerCraft.proxy.getGlobalCursorBlink();
    }

    /**
     * Gets the current render frame.
     */
    public static long getRenderFrame()
    {
        return ComputerCraft.proxy.getRenderFrame();
    }

    /**
     * Deletes a range of display lists.
     */
    public static void deleteDisplayLists(int list, int range)
    {
        ComputerCraft.proxy.deleteDisplayLists(list, range);
    }

    /**
     * Gets the fixed-width font renderer.
     */
    public static Object getFixedWidthFontRenderer()
    {
        return ComputerCraft.proxy.getFixedWidthFontRenderer();
    }

    /**
     * Plays a record at the specified world position.
     */
    public static void playRecord(
        SoundEvent record,
        String recordInfo,
        Level world,
        BlockPos pos
    )
    {
        ComputerCraft.proxy.playRecord(record, recordInfo, world, pos);
    }

    /**
     * Gets the record information stored in an item stack.
     */
    public static String getRecordInfo(@Nonnull ItemStack recordStack)
    {
        return ComputerCraft.proxy.getRecordInfo(recordStack);
    }
}