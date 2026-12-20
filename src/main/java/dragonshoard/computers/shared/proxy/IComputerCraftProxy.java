package dragonshoard.computers.shared.proxy;

import dragonshoard.computers.shared.computer.blocks.TileComputer;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import java.io.File;

public interface IComputerCraftProxy
{
    void preInit();

    void init();

    boolean isClient();

    boolean getGlobalCursorBlink();

    long getRenderFrame();

    void deleteDisplayLists(int list, int range);

    Object getFixedWidthFontRenderer();

    String getRecordInfo(@Nonnull ItemStack item);

    void playRecord(
        SoundEvent record,
        String recordInfo,
        Level world,
        BlockPos pos
    );

    Object getDiskDriveGUI(
        Inventory inventory,
        TileDiskDrive drive
    );

    Object getComputerGUI(
        TileComputer computer
    );

    Object getPrinterGUI(
        Inventory inventory,
        TilePrinter printer
    );

    Object getPrintoutGUI(
        Player player,
        InteractionHand hand
    );

    Object getPocketComputerGUI(
        Player player,
        InteractionHand hand
    );

    File getWorldDir(Level world);

    void handlePacket(
        ComputerCraftPacket packet,
        Player player
    );
}