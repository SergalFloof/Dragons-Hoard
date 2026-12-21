package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.computer.inventory.ContainerComputer;
import dragonshoard.computers.shared.peripheral.diskdrive.ContainerDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.ContainerPrinter;
import dragonshoard.computers.shared.pocket.inventory.ContainerPocketComputer;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MenuRegistration
{
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(
            ForgeRegistries.MENU_TYPES,
            DragonsComputers.MOD_ID
        );

    public static final RegistryObject<MenuType<ContainerComputer>> COMPUTER =
        MENUS.register(
            "computer",
            () -> IForgeMenuType.<ContainerComputer>create(ContainerComputer::new)
        );

    public static final RegistryObject<MenuType<ContainerDiskDrive>> DISK_DRIVE =
        MENUS.register(
            "disk_drive",
            () -> IForgeMenuType.<ContainerDiskDrive>create((id, inventory, data) ->
            {
                BlockPos pos = data.readBlockPos();
                BlockEntity entity = inventory.player.level().getBlockEntity(pos);
                if (!(entity instanceof TileDiskDrive drive))
                {
                    throw new IllegalStateException("Missing disk drive at " + pos);
                }
                return new ContainerDiskDrive(MenuRegistration.DISK_DRIVE.get(), id, inventory, drive);
            })
        );

    public static final RegistryObject<MenuType<ContainerPrinter>> PRINTER =
        MENUS.register(
            "printer",
            () -> IForgeMenuType.<ContainerPrinter>create((id, inventory, data) ->
            {
                BlockPos pos = data.readBlockPos();
                BlockEntity entity = inventory.player.level().getBlockEntity(pos);
                if (!(entity instanceof TilePrinter printer))
                {
                    throw new IllegalStateException("Missing printer at " + pos);
                }
                return new ContainerPrinter(MenuRegistration.PRINTER.get(), id, inventory, printer);
            })
        );

    public static final RegistryObject<MenuType<ContainerPocketComputer>> POCKET_COMPUTER =
        MENUS.register(
            "pocket_computer",
            () -> IForgeMenuType.<ContainerPocketComputer>create(ContainerPocketComputer::new)
        );

    private MenuRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        MENUS.register(eventBus);
    }
}
