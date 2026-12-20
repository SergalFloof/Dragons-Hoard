package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.registry.ItemRegistration;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public final class PeripheralItemFactory
{
    private PeripheralItemFactory()
    {
    }

    @Nonnull
    public static ItemStack create(IPeripheralTile tile)
    {
        return create(tile.getPeripheralType(), tile.getLabel(), 1);
    }

    @Nonnull
    public static ItemStack create(PeripheralType type, String label, int quantity)
    {
        switch (type)
        {
            case Speaker:
            case DiskDrive:
            case Printer:
            case Monitor:
            case AdvancedMonitor:
            case WirelessModem:
                return ItemRegistration.PERIPHERAL.get().create(type, label, quantity);

            case WiredModem:
            case Cable:
                return ItemRegistration.CABLE.get().create(type, label, quantity);

            case AdvancedModem:
                return ItemRegistration.ADVANCED_MODEM.get().create(type, label, quantity);
                
            case RFIDReader:
            case RFIDWriter:
            case MagneticReader:
            case LANNIC:
                return ItemRegistration.PERIPHERAL.get().create(type, label, quantity);
                
                

            default:
                return ItemStack.EMPTY;
        }
    }
}