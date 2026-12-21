package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.computer.blocks.BlockCommandComputer;
import dragonshoard.computers.shared.computer.blocks.BlockComputer;
import dragonshoard.computers.shared.peripheral.common.BlockCable;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheral;
//import dragonshoard.computers.shared.peripheral.lan.BlockLANWire;
import dragonshoard.computers.shared.peripheral.modem.BlockAdvancedModem;

import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockRegistration
{
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, DragonsComputers.MOD_ID);

    // Computers
    public static final RegistryObject<BlockComputer> COMPUTER =
        BLOCKS.register("computer", BlockComputer::new);

    public static final RegistryObject<BlockCommandComputer> COMMAND_COMPUTER =
        BLOCKS.register("command_computer", BlockCommandComputer::new);

    // Peripherals
    public static final RegistryObject<BlockPeripheral> PERIPHERAL =
        BLOCKS.register("peripheral", BlockPeripheral::new);

    public static final RegistryObject<BlockCable> CABLE =
        BLOCKS.register("cable", BlockCable::new);

    public static final RegistryObject<BlockAdvancedModem> ADVANCED_MODEM =
        BLOCKS.register("advanced_modem", BlockAdvancedModem::new);
    
    // LAN
    //public static final RegistryObject<BlockLANWire> LAN_WIRE =
    //    BLOCKS.register("lan_wire", BlockLANWire::new);

    private BlockRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
    }
}