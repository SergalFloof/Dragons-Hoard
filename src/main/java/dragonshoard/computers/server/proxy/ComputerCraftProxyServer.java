package dragonshoard.computers.server.proxy;

import dragonshoard.computers.shared.computer.blocks.TileComputer;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;
import dragonshoard.computers.shared.proxy.ComputerCraftProxyCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

import java.io.File;

public class ComputerCraftProxyServer extends ComputerCraftProxyCommon
{
    public ComputerCraftProxyServer()
    {
    }

    // IComputerCraftProxy implementation

    @Override
    public void init()
    {
        super.init();
    }

    @Override
    public boolean isClient()
    {
        return false;
    }

    @Override
    public boolean getGlobalCursorBlink()
    {
        return false;
    }

    @Override
    public long getRenderFrame()
    {
        return 0;
    }

    @Override
    public Object getFixedWidthFontRenderer()
    {
        return null;
    }

    @Override
    public void playRecord(SoundEvent record, String recordInfo, Level world, BlockPos pos)
    {
    }

    @Override
    public Object getDiskDriveGUI(Inventory inventory, TileDiskDrive drive)
    {
        return null;
    }

    @Override
    public Object getComputerGUI(TileComputer computer)
    {
        return null;
    }

    @Override
    public Object getPrinterGUI(Inventory inventory, TilePrinter printer)
    {
        return null;
    }

    @Override
    public Object getPrintoutGUI(Player player, InteractionHand hand)
    {
        return null;
    }

    @Override
    public Object getPocketComputerGUI(Player player, InteractionHand hand)
    {
        return null;
    }

    @Override
    public File getWorldDir(Level world)
    {
        return world.getServer()
            .getWorldPath(LevelResource.ROOT)
            .toFile();
    }
}