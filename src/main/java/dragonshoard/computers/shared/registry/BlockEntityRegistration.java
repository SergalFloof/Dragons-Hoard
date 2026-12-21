package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;

import dragonshoard.computers.shared.computer.blocks.TileCommandComputer;
import dragonshoard.computers.shared.computer.blocks.TileComputer;
import dragonshoard.computers.shared.peripheral.cardsystem.TileMagneticReader;
import dragonshoard.computers.shared.peripheral.cardsystem.TileRFIDReader;
import dragonshoard.computers.shared.peripheral.cardsystem.TileRFIDWriter;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
//import dragonshoard.computers.shared.peripheral.lan.TileLANNIC;
import dragonshoard.computers.shared.peripheral.modem.TileCable;
import dragonshoard.computers.shared.peripheral.modem.TileWirelessModem;
import dragonshoard.computers.shared.peripheral.modem.TileAdvancedModem;
import dragonshoard.computers.shared.peripheral.monitor.TileMonitor;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;
import dragonshoard.computers.shared.peripheral.speaker.TileSpeaker;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntityRegistration
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(
            ForgeRegistries.BLOCK_ENTITY_TYPES,
            DragonsComputers.MOD_ID
        );

    // Computers
    public static final RegistryObject<BlockEntityType<TileComputer>> COMPUTER =
        BLOCK_ENTITIES.register("computer", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileComputer(
                    BlockEntityRegistration.COMPUTER.get(),
                    pos,
                    state
                ),
                BlockRegistration.COMPUTER.get()
            ).build(null)
        );

    public static final RegistryObject<BlockEntityType<TileCommandComputer>> COMMAND_COMPUTER =
        BLOCK_ENTITIES.register("command_computer", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileCommandComputer(
                    BlockEntityRegistration.COMMAND_COMPUTER.get(),
                    pos,
                    state
                ),
                BlockRegistration.COMMAND_COMPUTER.get()
            ).build(null)
        );

    // Cable
    public static final RegistryObject<BlockEntityType<TileCable>> CABLE =
        BLOCK_ENTITIES.register("cable", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileCable(
                    BlockEntityRegistration.CABLE.get(),
                    pos,
                    state
                ),
                BlockRegistration.CABLE.get()
            ).build(null)
        );

    // Standard peripherals
    public static final RegistryObject<BlockEntityType<TileMonitor>> MONITOR =
        BLOCK_ENTITIES.register("monitor", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileMonitor(
                    BlockEntityRegistration.MONITOR.get(),
                    pos,
                    state
                ),
                BlockRegistration.PERIPHERAL.get()
            ).build(null)
        );

    public static final RegistryObject<BlockEntityType<TilePrinter>> PRINTER =
        BLOCK_ENTITIES.register("printer", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TilePrinter(
                    BlockEntityRegistration.PRINTER.get(),
                    pos,
                    state
                ),
                BlockRegistration.PERIPHERAL.get()
            ).build(null)
        );

    public static final RegistryObject<BlockEntityType<TileDiskDrive>> DISK_DRIVE =
        BLOCK_ENTITIES.register("disk_drive", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileDiskDrive(
                    BlockEntityRegistration.DISK_DRIVE.get(),
                    pos,
                    state
                ),
                BlockRegistration.PERIPHERAL.get()
            ).build(null)
        );

    public static final RegistryObject<BlockEntityType<TileSpeaker>> SPEAKER =
        BLOCK_ENTITIES.register("speaker", () ->
            BlockEntityType.Builder.of(
                (pos, state) -> new TileSpeaker(
                    BlockEntityRegistration.SPEAKER.get(),
                    pos,
                    state
                ),
                BlockRegistration.PERIPHERAL.get()
            ).build(null)
        );
    
    public static final RegistryObject<BlockEntityType<TileRFIDReader>> RFID_READER =
    	    BLOCK_ENTITIES.register("rfid_reader", () ->
    	        BlockEntityType.Builder.of(
    	            (pos, state) -> new TileRFIDReader(
    	                BlockEntityRegistration.RFID_READER.get(),
    	                pos,
    	                state
    	            ),
    	            BlockRegistration.PERIPHERAL.get()
    	        ).build(null)
    	    );
    
    public static final RegistryObject<BlockEntityType<TileRFIDWriter>> RFID_WRITER =
    	    BLOCK_ENTITIES.register("rfid_writer", () ->
    	        BlockEntityType.Builder.of(
    	            (pos, state) -> new TileRFIDWriter(
    	                BlockEntityRegistration.RFID_WRITER.get(),
    	                pos,
    	                state
    	            ),
    	            BlockRegistration.PERIPHERAL.get()
    	        ).build(null)
    	    );
    
    public static final RegistryObject<BlockEntityType<TileMagneticReader>> MAGNETIC_READER =
            BLOCK_ENTITIES.register("magnetic_reader", () ->
                BlockEntityType.Builder.of(
                    (pos, state) -> new TileMagneticReader(
                        BlockEntityRegistration.MAGNETIC_READER.get(),
                        pos,
                        state
                    ),
                    BlockRegistration.PERIPHERAL.get()
                ).build(null)
            );
    
 // public static final RegistryObject<BlockEntityType<TileLANNIC>> LAN_NIC =
//  BLOCK_ENTITIES.register("lan_nic", () ->
//      BlockEntityType.Builder.of(
//          (pos, state) -> new TileLANNIC(
//              BlockEntityRegistration.LAN_NIC.get(),
//              pos,
//              state
//          ),
//          BlockRegistration.PERIPHERAL.get()
//      ).build(null)
//  );

    // Wireless modem
    public static final RegistryObject<BlockEntityType<TileWirelessModem>> WIRELESS_MODEM =
        BLOCK_ENTITIES.register("wireless_modem", () ->
            BlockEntityType.Builder.of(
                TileWirelessModem::new,
                BlockRegistration.PERIPHERAL.get()
            ).build(null)
        );

    // Advanced modem
    public static final RegistryObject<BlockEntityType<TileAdvancedModem>> ADVANCED_MODEM =
        BLOCK_ENTITIES.register("advanced_modem", () ->
            BlockEntityType.Builder.of(
                TileAdvancedModem::new,
                BlockRegistration.ADVANCED_MODEM.get()
            ).build(null)
        );

    private BlockEntityRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        BLOCK_ENTITIES.register(eventBus);
    }
}