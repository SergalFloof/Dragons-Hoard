package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;

import dragonshoard.computers.shared.computer.items.ItemComputer;
import dragonshoard.computers.shared.computer.items.ItemCommandComputer;

import dragonshoard.computers.shared.peripheral.common.ItemPeripheral;
//import dragonshoard.computers.shared.peripheral.lan.ItemLANWire;
import dragonshoard.computers.shared.peripheral.common.ItemCable;
import dragonshoard.computers.shared.peripheral.cardsystem.ItemCard;
import dragonshoard.computers.shared.peripheral.common.ItemAdvancedModem;
import dragonshoard.computers.shared.media.items.ItemDiskLegacy;
import dragonshoard.computers.shared.media.items.ItemDiskExpanded;
import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.media.items.ItemTreasureDisk;
import dragonshoard.computers.shared.pocket.items.ItemPocketComputer;

import net.minecraft.world.item.Item;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ItemRegistration
{
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DragonsComputers.MOD_ID);

    // Computers
    public static final RegistryObject<ItemComputer> COMPUTER =
        ITEMS.register("computer", () ->
            new ItemComputer(BlockRegistration.COMPUTER.get())
        );

    public static final RegistryObject<ItemCommandComputer> COMMAND_COMPUTER =
        ITEMS.register("command_computer", () ->
            new ItemCommandComputer(BlockRegistration.COMMAND_COMPUTER.get())
        );

    // Peripherals
    public static final RegistryObject<ItemPeripheral> PERIPHERAL =
        ITEMS.register("peripheral", () ->
            new ItemPeripheral(
                BlockRegistration.PERIPHERAL.get(),
                new Item.Properties()
            )
        );

    public static final RegistryObject<ItemCable> CABLE =
        ITEMS.register("cable", () ->
            new ItemCable(
                BlockRegistration.CABLE.get(),
                new Item.Properties()
            )
        );

    public static final RegistryObject<ItemAdvancedModem> ADVANCED_MODEM =
        ITEMS.register("advanced_modem", () ->
            new ItemAdvancedModem(
                BlockRegistration.ADVANCED_MODEM.get(),
                new Item.Properties()
            )
        );
    
 // LAN
 // public static final RegistryObject<ItemLANWire> LAN_WIRE =
//      ITEMS.register("lan_wire", () ->
//          new ItemLANWire(
//              BlockRegistration.LAN_WIRE.get(),
//              new Item.Properties()
//          )
//      );

    // Media
    public static final RegistryObject<ItemDiskLegacy> DISK =
        ITEMS.register("disk", ItemDiskLegacy::new);

    public static final RegistryObject<ItemDiskExpanded> DISK_EXPANDED =
        ITEMS.register("disk_expanded", ItemDiskExpanded::new);

    public static final RegistryObject<ItemPrintout> PRINTOUT =
        ITEMS.register("printout", ItemPrintout::new);

    public static final RegistryObject<ItemTreasureDisk> TREASURE_DISK =
        ITEMS.register("treasure_disk", ItemTreasureDisk::new);

    // Pocket computer
    public static final RegistryObject<ItemPocketComputer> POCKET_COMPUTER =
        ITEMS.register("pocket_computer", ItemPocketComputer::new);
    
 // Immibis Peripherals cards
    public static final RegistryObject<ItemCard> RFID_CARD =
        ITEMS.register("rfid_card", ItemCard::new);

    public static final RegistryObject<ItemCard> MAGNETIC_CARD =
        ITEMS.register("magnetic_card", ItemCard::new);

    private ItemRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}